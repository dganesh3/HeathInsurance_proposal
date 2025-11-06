package com.businessoptions.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.businessoptions.client.ProposalFiegnClient;
import com.businessoptions.entity.MemberDetails;
import com.businessoptions.entity.MemberPremium;
import com.businessoptions.entity.ProposalDetails;
import com.businessoptions.entity.ProposalFinalPremium;
import com.businessoptions.repository.MemberDetailsRepository;
import com.businessoptions.repository.MemberPremiumRepository;
import com.businessoptions.repository.ProposalDetailsRepository;
import com.businessoptions.repository.ProposalFinalPremiumRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.transaction.Transactional;
@Service
public class OneService {
	
	@Autowired
	private ProposalDetailsRepository proposalDetailsRepository;
	@Autowired
	private MemberDetailsRepository memberDetailsRepository;
	@Autowired
	private MemberPremiumRepository memberPremiumRepository;
	@Autowired
	private ProposalFinalPremiumRepository proposalFinalPremiumRepository;
	@Autowired
	private ProposalFiegnClient proposalFiegnClient;
	
	
	
//	 @Override
	@Transactional
    public ProposalDetails saveOrUpdateFullProposal(ProposalDetails proposal_UI,
                                                    ProposalDetails proposal_DB,
                                                    String action) {

        boolean isCreate = "create".equalsIgnoreCase(action);

        // 1️⃣ Handle ProposalDetails ID
        if (isCreate) {
            if (proposal_UI.getProposalID() == null || proposal_UI.getProposalID().isEmpty()) {
                ProposalDetails lastProposal = proposalDetailsRepository.findTopByOrderByIdDesc();
                int nextId = 1;
                if (lastProposal != null && lastProposal.getProposalID() != null) {
                    try {
                        nextId = Integer.parseInt(lastProposal.getProposalID().split("-")[1]) + 1;
                    } catch (Exception ignored) {}
                }
                proposal_UI.setProposalID(String.format("PROP-%03d", nextId));
            }
        } else {
            if (proposal_DB == null) throw new IllegalArgumentException("Proposal not found for edit.");
            proposal_UI.setId(proposal_DB.getId());
            proposal_UI.setProposalID(proposal_DB.getProposalID());
        }

        // 2️⃣ Generate memberIds and suffixes
        if (proposal_UI.getMemberDetails() != null && !proposal_UI.getMemberDetails().isEmpty()) {
            generateMemberIds(proposal_UI.getMemberDetails(), isCreate);
        }

        // 3️⃣ Save ProposalDetails
        ProposalDetails savedProposal = proposalDetailsRepository.save(proposal_UI);

        // 4️⃣ Save MemberDetails + MemberPremium
        if (proposal_UI.getMemberDetails() != null) {
            for (MemberDetails member : proposal_UI.getMemberDetails()) {
                member.setProposalDetails(savedProposal);

                // Edit: assign existing IDs
                if (!isCreate && member.getId() == null && proposal_DB != null) {
                    proposal_DB.getMemberDetails().stream()
                            .filter(m -> m.getFullName().equals(member.getFullName()))
                            .findFirst()
                            .ifPresent(e -> member.setId(e.getId()));
                }

                MemberDetails savedMember = memberDetailsRepository.save(member);

                if (member.getMemberPremium() != null) {
                    MemberPremium premium = member.getMemberPremium();
                    premium.setMemberDetails(savedMember);
                    premium.setFullName(savedMember.getFullName());

                    // Edit: assign existing premium ID
                    if (!isCreate && premium.getId() == null) {
                        Optional<MemberPremium> existing = memberPremiumRepository
                                .findByMemberDetailsAndFullName(savedMember, premium.getFullName());
                        existing.ifPresent(e -> premium.setId(e.getId()));
                    }

                    memberPremiumRepository.save(premium);
                }
            }
        }

        // 5️⃣ Save ProposalFinalPremium
        if (proposal_UI.getProposalFinalPremium() != null) {
            ProposalFinalPremium finalPremium = proposal_UI.getProposalFinalPremium();
            finalPremium.setProposalDetails(savedProposal);

            if (!isCreate && finalPremium.getId() == null) {
                ProposalFinalPremium existing = proposalFinalPremiumRepository
                        .findByProposalDetailsId(savedProposal.getId());
                if (existing != null) finalPremium.setId(existing.getId());
            }

            proposalFinalPremiumRepository.save(finalPremium);
        }

        // 6️⃣ Remote service sync
        ObjectMapper mapper = new ObjectMapper();
        ProposalDetails remoteProposal = mapper.convertValue(savedProposal, ProposalDetails.class);
        resetIdsAndUniques(remoteProposal);
        proposalFiegnClient.saveOrUpdateFullProposal(remoteProposal, action);

        return savedProposal;
    }

    private void generateMemberIds(List<MemberDetails> members, boolean isCreate) {
        String familyId = null;
        int maxSuffix = 0;

        if (!isCreate) {
            for (MemberDetails m : members) {
                if (m.getId() != null && m.getMemberId() != null) {
                    familyId = m.getMemberId();
                    break;
                }
            }
            if (familyId != null) {
                List<MemberDetails> existingMembers = memberDetailsRepository.findByMemberId(familyId);
                maxSuffix = existingMembers.stream().mapToInt(MemberDetails::getSuffix).max().orElse(0);
            }
        }

        for (int i = 0; i < members.size(); i++) {
            MemberDetails member = members.get(i);

            if (isCreate) {
                if (i == 0) {
                    String lastId = memberDetailsRepository.findMaxMemberId();
                    long next = 1;
                    if (lastId != null && lastId.startsWith("AHMEMBER-")) {
                        next = Long.parseLong(lastId.substring(9)) + 1;
                    }
                    familyId = String.format("AHMEMBER-%06d", next);
                    member.setMemberId(familyId);
                    member.setSuffix(1);
                } else {
                    member.setMemberId(familyId);
                    member.setSuffix(i + 1);
                }
            } else {
                if (member.getId() != null) {
                    MemberDetails existing = memberDetailsRepository.findById(member.getId())
                            .orElseThrow(() -> new IllegalArgumentException("Member not found: " + member.getId()));
                    member.setMemberId(existing.getMemberId());
                    member.setSuffix(existing.getSuffix());
                } else {
                    maxSuffix++;
                    member.setMemberId(familyId);
                    member.setSuffix(maxSuffix);
                }
            }

            member.setFullName(
                ((member.getIntial() != null ? member.getIntial() : "") + " "
                + (member.getFirstName() != null ? member.getFirstName() : "") + " "
                + (member.getLastName() != null ? member.getLastName() : "")).trim()
            );
        }
    }

    private void resetIdsAndUniques(ProposalDetails proposal) {
        if (proposal == null) return;

        proposal.setId(null);
//        proposal.setProposalID(null);

        if (proposal.getProposalFinalPremium() != null)
            proposal.getProposalFinalPremium().setId(null);

        if (proposal.getMemberDetails() != null) {
            for (MemberDetails member : proposal.getMemberDetails()) {
                member.setId(null);
                if (member.getMemberPremium() != null)
                    member.getMemberPremium().setId(null);
            }
        }
    }
	


	public String uploadProfile(MultipartFile file, String memberId, String fullName, String email)
			throws IOException {
		// Base directory
		String baseDir = "C:/Quotation/";
		Path emailDir = Paths.get(baseDir, email);
		if (!Files.exists(emailDir)) {
			Files.createDirectories(emailDir);
		}

		String safeFullName = fullName.replaceAll("\\s+", "_");

		String originalName = Optional.ofNullable(file.getOriginalFilename()).filter(n -> !n.isEmpty())
				.orElse("file.jpg").replaceAll("\\s+", "_"); // replace spaces

		String fileName = memberId + "_" + safeFullName + "_" + System.currentTimeMillis() + "_" + originalName;

		Path filePath = emailDir.resolve(fileName);

		Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

		return "/quotation/" + email + "/" + fileName;
	}


	
	
	

}

package com.insurance.proposal.service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.commonModule.entities.MemberDetails;
import com.commonModule.entities.MemberPremium;
import com.commonModule.entities.ProposalDetails;
import com.commonModule.entities.ProposalFinalPremium;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.insurance.proposal.repository.MemberDetailsRepository;
import com.insurance.proposal.repository.MemberPremiumRepository;
import com.insurance.proposal.repository.ProposalDetailsRepository;
import com.insurance.proposal.repository.ProposalFinalPremiumRepository;

import jakarta.transaction.Transactional;

@Service
public class ProposalService {
//	@Autowired
//    private ProposalClient proposalClient;
	
	@Autowired
	private ProposalDetailsRepository proposalDetailsRepository;
	@Autowired
	private MemberDetailsRepository memberDetailsRepository;
	@Autowired
	private MemberPremiumRepository memberPremiumRepository;
	@Autowired
	private ProposalFinalPremiumRepository proposalFinalPremiumRepository;
	
	public ProposalDetails saveOrUpdateProposal(ProposalDetails proposal, String action) {
      
        if ("edit".equalsIgnoreCase(action) && proposal.getId() == null) {
            throw new IllegalArgumentException("ID is required for edit action");
        }
        return proposalDetailsRepository.save(proposal);
    }

    // Save or update ProposalFinalPremium locally with action
    public ProposalFinalPremium saveOrUpdateFinalPremium(ProposalFinalPremium premium, String action) {
        if ("edit".equalsIgnoreCase(action) && premium.getId() == null) {
            throw new IllegalArgumentException("ID is required for edit action");
        }
        return proposalFinalPremiumRepository.save(premium);
    }

    // Save or update list of MemberPremiums locally with action
    public List<MemberPremium> saveOrUpdateMemberPremiums(List<MemberPremium> premiums, String action) {
        if ("edit".equalsIgnoreCase(action)) {
            for (MemberPremium p : premiums) {
                if (p.getId() == null) {
                    throw new IllegalArgumentException("All premiums must have ID for edit action");
                }
            }
        }
        return memberPremiumRepository.saveAll(premiums);
    }

    // Save or update MemberDetails locally with action
    public List<MemberDetails> saveOrUpdateMembers(String membersJson, Map<String, MultipartFile> files, String action) {
        try {
            ObjectMapper mapper = new ObjectMapper()
                    .registerModule(new JavaTimeModule())
                    .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

            List<MemberDetails> members = Arrays.asList(
                    mapper.readValue(membersJson, MemberDetails[].class)
            );

            if ("edit".equalsIgnoreCase(action)) {
                for (MemberDetails m : members) {
                    if (m.getId() == null) {
                        throw new IllegalArgumentException("All members must have ID for edit action");
                    }
                }
            }

            return memberDetailsRepository.saveAll(members);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error saving/updating members locally: " + e.getMessage());
        }
    } 
    
    
    @Transactional
    public ProposalDetails saveOrUpdateFullProposal(ProposalDetails proposal_UI, String action) {

        // Find existing proposal by proposalID (business key)
        ProposalDetails proposal_DB = proposalDetailsRepository.findByProposalID(proposal_UI.getProposalID());
        boolean isCreate = proposal_DB == null;

        if (!isCreate) {
            // Map existing IDs
            mapExistingIds(proposal_UI, proposal_DB);
        } else {
            // Reset only DB-generated IDs for new insert
            resetDbIds(proposal_UI);
        }

        // 1️⃣ Save ProposalDetails
        ProposalDetails savedProposal = proposalDetailsRepository.save(proposal_UI);

        // 2️⃣ Save MemberDetails + MemberPremium
        if (proposal_UI.getMemberDetails() != null) {
            for (MemberDetails member : proposal_UI.getMemberDetails()) {
                member.setProposalDetails(savedProposal);
                MemberDetails savedMember = memberDetailsRepository.save(member);

                if (member.getMemberPremium() != null) {
                    MemberPremium premium = member.getMemberPremium();
                    premium.setMemberDetails(savedMember);
                    premium.setFullName(savedMember.getFullName());
                    memberPremiumRepository.save(premium);
                }
            }
        }

        // 3️⃣ Save ProposalFinalPremium
        if (proposal_UI.getProposalFinalPremium() != null) {
            ProposalFinalPremium finalPremium = proposal_UI.getProposalFinalPremium();
            finalPremium.setProposalDetails(savedProposal);
            proposalFinalPremiumRepository.save(finalPremium);
        }

        return savedProposal;
    }

    private void resetDbIds(ProposalDetails proposal) {
        proposal.setId(null);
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

    private void mapExistingIds(ProposalDetails proposal_UI, ProposalDetails proposal_DB) {
        proposal_UI.setId(proposal_DB.getId());

        // ProposalFinalPremium
        if (proposal_UI.getProposalFinalPremium() != null && proposal_DB.getProposalFinalPremium() != null)
            proposal_UI.getProposalFinalPremium().setId(proposal_DB.getProposalFinalPremium().getId());

        // MemberDetails + MemberPremium
        if (proposal_UI.getMemberDetails() != null && proposal_DB.getMemberDetails() != null) {
            for (MemberDetails member : proposal_UI.getMemberDetails()) {
                Optional<MemberDetails> existingMember = proposal_DB.getMemberDetails().stream()
                        .filter(m -> m.getFullName().equals(member.getFullName()))
                        .findFirst();
                existingMember.ifPresent(m -> {
                    member.setId(m.getId());
                    if (member.getMemberPremium() != null && m.getMemberPremium() != null)
                        member.getMemberPremium().setId(m.getMemberPremium().getId());
                });
            }
        }
    }

}

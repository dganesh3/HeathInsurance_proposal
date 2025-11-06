package com.businessoptions.service.impl;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.businessoptions.repository.MemberDetailsRepository;
import com.businessoptions.repository.ProposalDetailsRepository;
import com.businessoptions.repository.ProposalFinalPremiumRepository;
import com.businessoptions.service.ProposalDetailsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.businessoptions.client.ProposalFiegnClient;
import com.businessoptions.entity.MemberDetails;
import com.businessoptions.entity.ProposalDetails;
import com.businessoptions.entity.ProposalFinalPremium;

import jakarta.transaction.Transactional;

@Service
public class ProposalDetailsServiceImpl implements ProposalDetailsService {

	@Autowired
	private ProposalDetailsRepository proposalDetailsRepository;

	@Autowired
	private ProposalFinalPremiumRepository proposalFinalPremiumRepository;
	@Autowired
	private MemberDetailsRepository memberDetailsRepository;

	@Autowired
	private ProposalFiegnClient proposalFiegnClient;

	@Override
	public ProposalDetails saveProposalDetails(ProposalDetails proposalDetails) {

		// Generate proposalID if not already set
		if (proposalDetails.getProposalID() == null || proposalDetails.getProposalID().isEmpty()) {
			// Fetch the last saved proposal to determine the next number
			ProposalDetails lastProposal = proposalDetailsRepository.findTopByOrderByIdDesc();
			int nextId = 1; // default if no proposals exist
			if (lastProposal != null && lastProposal.getProposalID() != null) {
				String lastId = lastProposal.getProposalID(); // e.g., "PROP-003"
				String[] parts = lastId.split("-");
				if (parts.length == 2) {
					try {
						nextId = Integer.parseInt(parts[1]) + 1;
					} catch (NumberFormatException e) {
						nextId = 1; // fallback
					}
				}
			}
			proposalDetails.setProposalID(String.format("PROP-%03d", nextId));
		}

		// First, save ProposalDetails
		ProposalDetails savedDetails = proposalDetailsRepository.save(proposalDetails);

		// Explicitly save MemberDetails (if any)
		if (proposalDetails.getMemberDetails() != null) {
			for (MemberDetails member : proposalDetails.getMemberDetails()) {
				member.setProposalDetails(savedDetails); // set the FK
				memberDetailsRepository.save(member); // save explicitly
			}
		}

		return savedDetails;
	}

	@Override
	public ProposalFinalPremium saveProposalFinalPremium(Integer proposalDetailsId,
			ProposalFinalPremium proposalFinalPremium) {
		// Fetch the ProposalDetails first
		ProposalDetails proposalDetails = proposalDetailsRepository.findById(proposalDetailsId).orElseThrow(
				() -> new IllegalArgumentException("ProposalDetails not found with id: " + proposalDetailsId));

		// Set the relationship
		proposalFinalPremium.setProposalDetails(proposalDetails);

		// Save the ProposalFinalPremium
		return proposalFinalPremiumRepository.save(proposalFinalPremium);
	}

	@Override
	public ProposalDetails getProposalDetailsById(Integer id) {

		return proposalDetailsRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("id not found with id : " + id));

	}

	@Override
	public List<ProposalDetails> getAllProposalDetails() {
		return proposalDetailsRepository.findAll();
	}

	@Override
	@Transactional
	public ProposalDetails saveOrUpdateProposal(ProposalDetails proposal_UI, ProposalDetails proposal_DB,
			String action) {

		boolean isCreate = "create".equalsIgnoreCase(action);

		// 1️⃣ Generate ProposalID if creating
		if (isCreate) {
			if (proposal_UI.getProposalID() == null || proposal_UI.getProposalID().isEmpty()) {
				ProposalDetails lastProposal = proposalDetailsRepository.findTopByOrderByIdDesc();
				int nextId = 1;

				if (lastProposal != null && lastProposal.getProposalID() != null) {
					String[] parts = lastProposal.getProposalID().split("-");
					if (parts.length == 2) {
						try {
							nextId = Integer.parseInt(parts[1]) + 1;
						} catch (NumberFormatException e) {
							nextId = 1;
						}
					}
				}
				proposal_UI.setProposalID(String.format("PROP-%03d", nextId));
			}
		} else {
			if (proposal_DB == null)
				throw new IllegalArgumentException("Proposal not found for edit.");
			proposal_UI.setId(proposal_DB.getId());
			proposal_UI.setProposalID(proposal_DB.getProposalID());
		}

		// 2️⃣ Save ProposalDetails locally
		ProposalDetails savedDetails = proposalDetailsRepository.save(proposal_UI);

		// 3️⃣ Save MemberDetails locally
		if (proposal_UI.getMemberDetails() != null) {
			for (MemberDetails member : proposal_UI.getMemberDetails()) {
				if (Boolean.TRUE.equals(member.isDeleted())) {
					if (!isCreate && member.getId() != null) {
						memberDetailsRepository.deleteById(member.getId());
					}
					continue;
				}

				member.setProposalDetails(savedDetails);

				if (!isCreate && member.getId() == null && proposal_DB.getMemberDetails() != null) {
					Optional<MemberDetails> existing = proposal_DB.getMemberDetails().stream()
							.filter(m -> m.getFullName().equals(member.getFullName())).findFirst();
					existing.ifPresent(e -> member.setId(e.getId()));
				}

				memberDetailsRepository.save(member);
			}
		}

		ObjectMapper objectMapper = new ObjectMapper();

		ProposalDetails remoteProposal = objectMapper.convertValue(savedDetails, ProposalDetails.class);

		remoteProposal.setId(null);

		proposalFiegnClient.saveOrUpdateProposal(remoteProposal, action);

		return savedDetails;
	}

	@Override
	@Transactional
	public ProposalFinalPremium saveOrUpdateProposalFinalPremium(Integer proposalDetailsId,
			ProposalFinalPremium premium_UI, String action) {

		// 1️⃣ Fetch ProposalDetails
		ProposalDetails proposalDetails = proposalDetailsRepository.findById(proposalDetailsId).orElseThrow(
				() -> new IllegalArgumentException("ProposalDetails not found with id: " + proposalDetailsId));

		ProposalFinalPremium savedPremium;

		// 2️⃣ Handle edit
		if ("edit".equalsIgnoreCase(action)) {
			ProposalFinalPremium existingPremium = proposalFinalPremiumRepository
					.findByProposalDetailsId(proposalDetailsId);
			if (existingPremium != null) {
				existingPremium.setGrandTotal(premium_UI.getGrandTotal());
				savedPremium = proposalFinalPremiumRepository.save(existingPremium);
			} else {
				premium_UI.setProposalDetails(proposalDetails);
				savedPremium = proposalFinalPremiumRepository.save(premium_UI);
			}
		} else { // 3️⃣ Handle create
			premium_UI.setProposalDetails(proposalDetails);
			savedPremium = proposalFinalPremiumRepository.save(premium_UI);
		}

		ObjectMapper mapper = new ObjectMapper();

		// 4️⃣ Prepare for remote service
		ProposalFinalPremium remotePremium = mapper.convertValue(premium_UI, ProposalFinalPremium.class);
		remotePremium.setId(null);

		proposalFiegnClient.saveOrUpdateFinalPremium(remotePremium, action);

		return savedPremium;
	}

	@Override
	public ProposalFinalPremium getPremiumById(Integer premiumId) {
		return proposalFinalPremiumRepository.findById(premiumId)
				.orElseThrow(() -> new RuntimeException("premiumId not found :" + premiumId));
	}

	@Override
	public Page<ProposalDetails> getProposals(int page, int size) {
		return proposalDetailsRepository.findAll(PageRequest.of(page, size));
	}

	public Page<ProposalDetails> getProposals(int page, int size, String search) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
		if (search == null || search.isEmpty()) {
			return proposalDetailsRepository.findAll(pageable);
		} else {
			return proposalDetailsRepository.searchProposals(search, pageable);
		}
	}

}

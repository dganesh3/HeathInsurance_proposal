package com.businessoptions.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.businessoptions.entity.ProposalDetails;
import com.businessoptions.entity.ProposalFinalPremium;

public interface ProposalDetailsService {
	
	ProposalDetails saveProposalDetails(ProposalDetails proposalDetails);
	
//	ProposalFinalPremium saveProposalFinalPremium(ProposalFinalPremium proposalFinalPremium);

	ProposalFinalPremium saveProposalFinalPremium(Integer proposalDetailsId, ProposalFinalPremium proposalFinalPremium);

	
	ProposalDetails getProposalDetailsById(Integer id);
	
	List<ProposalDetails> getAllProposalDetails();

//	ProposalDetails saveOrUpdateProposal(ProposalDetails proposal_UI, ProposalDetails proposal_DB);

	ProposalDetails saveOrUpdateProposal(ProposalDetails proposal_UI, ProposalDetails proposal_DB, String action);

//	ProposalFinalPremium saveOrUpdateProposalFinalPremium(Integer proposalDetailsId, ProposalFinalPremium premium_UI,
//			ProposalFinalPremium premium_DB, String action);
//
	ProposalFinalPremium getPremiumById(Integer premiumId);

	ProposalFinalPremium saveOrUpdateProposalFinalPremium(Integer proposalDetailsId, ProposalFinalPremium premium_UI,
			String action);
	public Page<ProposalDetails> getProposals(int page, int size);
	
	public Page<ProposalDetails> getProposals(int page, int size, String search);
	
}

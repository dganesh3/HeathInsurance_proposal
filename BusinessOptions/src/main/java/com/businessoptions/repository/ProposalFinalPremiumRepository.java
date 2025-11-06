package com.businessoptions.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.businessoptions.entity.ProposalFinalPremium;

public interface ProposalFinalPremiumRepository  extends JpaRepository<ProposalFinalPremium, Integer>{

	ProposalFinalPremium findByProposalDetailsId(Integer proposalDetailsId);

}

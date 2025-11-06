package com.insurance.proposal.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.commonModule.entities.ProposalFinalPremium;

public interface ProposalFinalPremiumRepository  extends JpaRepository<ProposalFinalPremium, Integer>{

	ProposalFinalPremium findByProposalDetailsId(Integer id);

}

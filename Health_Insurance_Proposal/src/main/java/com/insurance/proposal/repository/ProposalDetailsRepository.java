package com.insurance.proposal.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.commonModule.entities.ProposalDetails;

public interface ProposalDetailsRepository extends JpaRepository<ProposalDetails, Integer>{

	ProposalDetails findByProposalID(String proposalID);

}

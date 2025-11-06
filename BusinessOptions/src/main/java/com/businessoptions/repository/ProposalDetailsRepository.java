package com.businessoptions.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.businessoptions.entity.ProposalDetails;

public interface ProposalDetailsRepository extends JpaRepository<ProposalDetails, Integer>{

	ProposalDetails findTopByOrderByIdDesc();
	
	 Page<ProposalDetails> findAll(Pageable pageable);
	 
	  @Query("SELECT p FROM ProposalDetails p " +
	           "WHERE p.premiumSpecified LIKE %:search% " +
	           "OR p.product.productName LIKE %:search% " +
	           "OR str(p.proposalID) LIKE %:search%")
	    Page<ProposalDetails> searchProposals(@Param("search") String search, Pageable pageable);
	  
	  @Query(
			    value = "SELECT * FROM proposal_details p " +
			            "WHERE p.proposal_id LIKE CONCAT('%', :search, '%') " +
			            "OR p.product_id IN (SELECT id FROM product WHERE product_name LIKE CONCAT('%', :search, '%')) " +
			            "OR CAST(p.premium_specified AS CHAR) LIKE CONCAT('%', :search, '%') " +
			            "ORDER BY p.id ASC",
			    countQuery = "SELECT COUNT(*) FROM proposal_details p " +
			                 "WHERE p.proposal_id LIKE CONCAT('%', :search, '%') " +
			                 "OR p.product_id IN (SELECT id FROM product WHERE product_name LIKE CONCAT('%', :search, '%'))",
			    nativeQuery = true
			)
			Page<ProposalDetails> searchProposalsNative(@Param("search") String search, Pageable pageable);


}

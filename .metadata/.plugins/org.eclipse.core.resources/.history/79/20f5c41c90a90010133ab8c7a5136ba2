package com.businessoptions.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.businessoptions.entity.MemberDetails;

public interface MemberDetailsRepository extends JpaRepository<MemberDetails, Integer> {
	 @Query("SELECT MAX(m.memberId) FROM MemberDetails m")
	    String findMaxMemberId();

	    // Count how many members exist for a given memberId (i.e., in the family)
	    int countByMemberId(String memberId);
	    
	    @Query(value = "SELECT m.member_id FROM member_details m WHERE m.proposal_id = :proposalId LIMIT 1", nativeQuery = true)
	    String findFamilyIdByProposalId(@Param("proposalId") Integer proposalId);


	    @Query("SELECT COALESCE(MAX(m.suffix), 0) FROM MemberDetails m WHERE m.memberId = :memberId")
	    int findMaxSuffixByMemberId(@Param("memberId") String memberId);
	    
	    @Query("SELECT m.memberId FROM MemberDetails m WHERE m.proposalDetails.id = :proposalId")
	    List<String> findFamilyIdsByProposalId(@Param("proposalId") Integer proposalId, Pageable pageable);
	    
	    List<MemberDetails> findByMemberId(String memberId);

		

}

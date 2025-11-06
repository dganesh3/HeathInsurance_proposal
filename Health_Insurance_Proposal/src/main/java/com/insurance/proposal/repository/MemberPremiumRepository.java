package com.insurance.proposal.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.commonModule.entities.MemberDetails;
import com.commonModule.entities.MemberPremium;

public interface MemberPremiumRepository extends JpaRepository<MemberPremium, Integer> {

	Optional<MemberPremium> findByMemberDetailsAndFullName(MemberDetails savedMember, String fullName);

}

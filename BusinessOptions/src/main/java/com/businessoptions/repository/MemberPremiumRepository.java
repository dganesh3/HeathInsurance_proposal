package com.businessoptions.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.businessoptions.entity.MemberDetails;
import com.businessoptions.entity.MemberPremium;

public interface MemberPremiumRepository extends JpaRepository<MemberPremium, Integer>{

	Optional<MemberPremium> findByMemberDetailsAndFullName(MemberDetails member, String fullName);

}

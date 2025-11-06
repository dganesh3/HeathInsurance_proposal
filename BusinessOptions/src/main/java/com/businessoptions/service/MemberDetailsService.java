package com.businessoptions.service;

import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import com.businessoptions.entity.MemberDetails;

public interface MemberDetailsService 
{
	
//	MemberDetails saveMember(MemberDetails memberDetails);
//	 public MemberDetails addMember(MemberDetails member, String familyMemberId);
//	 public List<MemberDetails> saveAll(List<MemberDetails> members) ;
	 List<MemberDetails> saveAllWithProfiles(List<MemberDetails> members, Map<String, MultipartFile> profileFiles
			);

	 List<MemberDetails> saveOrUpdateMembers(List<MemberDetails> members, Map<String, MultipartFile> profileFiles,
			String action);
}

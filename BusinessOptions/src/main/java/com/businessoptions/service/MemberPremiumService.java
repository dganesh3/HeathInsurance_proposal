package com.businessoptions.service;

import java.util.List;
import java.util.Optional;

import com.businessoptions.entity.MemberDetails;
import com.businessoptions.entity.MemberPremium;

public interface MemberPremiumService {
	
	
	MemberPremium saveMemberPremium(MemberPremium memberPremium);
	
	MemberPremium getMemberPremiumById(Integer id);

	List<MemberPremium> saveAll(List<MemberPremium> premiums);

	List<MemberPremium> saveOrUpdatePremiums(List<MemberPremium> premiums, String action);

//	List<MemberPremium> saveAll(List<MemberPremium> premiums, List<MemberDetails> savedMembers);
	
	

}

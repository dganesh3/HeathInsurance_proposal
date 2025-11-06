package com.businessoptions.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.businessoptions.repository.MemberDetailsRepository;
import com.businessoptions.repository.MemberPremiumRepository;
import com.businessoptions.service.MemberPremiumService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.businessoptions.client.ProposalFiegnClient;
import com.businessoptions.entity.MemberDetails;
import com.businessoptions.entity.MemberPremium;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

@Service
public class MemberPremiumServiceImpl  implements MemberPremiumService
{
	@Autowired
	private MemberPremiumRepository memberPremiumRepository;
	@Autowired
	private MemberDetailsRepository memberDetailsRepository;
	@Autowired
	private ProposalFiegnClient proposalFiegnClient;
	

	@Override
	public MemberPremium saveMemberPremium(MemberPremium memberPremium) {
		return memberPremiumRepository.save(memberPremium); 
	}

	@Override
	public MemberPremium getMemberPremiumById(Integer id) {
		MemberPremium  memberPremium= memberPremiumRepository.findById(id).orElseThrow(()-> new RuntimeException("id not found with the :"+id));
		return memberPremium;
	}

	@Override
	 @Transactional
	    public List<MemberPremium> saveAll(List<MemberPremium> premiums) {
	        if (premiums == null || premiums.isEmpty()) {
	            throw new IllegalArgumentException("Premium list cannot be empty");
	        }

	        List<MemberPremium> savedPremiums = new ArrayList<>();

	        for (MemberPremium p : premiums) {
	            if (p.getMemberDetails() == null || p.getMemberDetails().getId() == null) {
	                throw new IllegalArgumentException("MemberDetails ID missing for a premium");
	            }

	            // Fetch only the member by ID
	            MemberDetails member = memberDetailsRepository.findById(p.getMemberDetails().getId())
	                    .orElseThrow(() -> new EntityNotFoundException(
	                            "Member not found for ID: " + p.getMemberDetails().getId()));

	            // Link premium to member
	            p.setMemberDetails(member);
	            p.setFullName(member.getFullName());

	            MemberPremium saved = memberPremiumRepository.save(p);

	            // Link back to member in-memory
	            member.setMemberPremium(saved);

	            savedPremiums.add(saved);
	        }

	        return savedPremiums;
	    }
	
	@Override
	@Transactional
	public List<MemberPremium> saveOrUpdatePremiums(List<MemberPremium> premiums, String action) {
	    if (premiums == null || premiums.isEmpty()) {
	        throw new IllegalArgumentException("Premium list cannot be empty");
	    }

	    boolean isCreate = "create".equalsIgnoreCase(action);
	    List<MemberPremium> savedPremiums = new ArrayList<>();

	    for (MemberPremium premium : premiums) {
	        if (premium.getMemberDetails() == null || premium.getMemberDetails().getId() == null) {
	            throw new IllegalArgumentException("MemberDetails ID missing for a premium");
	        }

	        // Fetch member from DB
	        MemberDetails member = memberDetailsRepository.findById(premium.getMemberDetails().getId())
	                .orElseThrow(() -> new EntityNotFoundException(
	                        "Member not found for ID: " + premium.getMemberDetails().getId()));

	        premium.setMemberDetails(member);
	        premium.setFullName(member.getFullName());

	        // Preserve existing ID for edit
	        if (!isCreate && premium.getId() == null) {
	            Optional<MemberPremium> existing = memberPremiumRepository.findByMemberDetailsAndFullName(
	                    member, premium.getFullName());
	            existing.ifPresent(e -> premium.setId(e.getId()));
	        }

	        // Save locally
	        MemberPremium saved = memberPremiumRepository.save(premium);
	        member.setMemberPremium(saved);
	        savedPremiums.add(saved);
	    }
	    
	    ObjectMapper mapper=new ObjectMapper();

	    // Reset IDs for remote service
	    List<MemberPremium> remotePremiums = savedPremiums.stream()
	            .map(p -> {
	                MemberPremium copy =mapper.convertValue(p, MemberPremium.class);
//	                copy.setFullName(p.getFullName());
//	                copy.setPremium(p.getPremium());
	                copy.setMemberDetails(null); // avoid sending local DB IDs
	                copy.setId(null);
	                return copy;
	            }).toList();

	    // Send to remote service
	    proposalFiegnClient.saveOrUpdateMemberPremiums(remotePremiums, action);

	    return savedPremiums;
	}




}

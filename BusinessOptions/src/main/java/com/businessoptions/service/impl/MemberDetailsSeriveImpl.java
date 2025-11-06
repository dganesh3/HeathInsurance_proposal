package com.businessoptions.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.businessoptions.repository.MemberDetailsRepository;
import com.businessoptions.service.MemberDetailsService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.businessoptions.client.ProposalFiegnClient;
import com.businessoptions.entity.MemberDetails;

import jakarta.transaction.Transactional;

@Service
public class MemberDetailsSeriveImpl implements MemberDetailsService {
	@Autowired
	private MemberDetailsRepository memberDetailsRepository;
	@Autowired
	private ProposalFiegnClient proposalFiegnClient;

	@Transactional
	public List<MemberDetails> saveAllWithProfiles(List<MemberDetails> members,
			Map<String, MultipartFile> profileFiles) {
		List<MemberDetails> savedList = new ArrayList<>();
		String familyId = null;

		for (int i = 0; i < members.size(); i++) {
			MemberDetails member = members.get(i);

			// Generate memberId
			if (i == 0) {
				String lastId = memberDetailsRepository.findMaxMemberId(); // e.g., AHMEMBER-000012
				long next = 1;
				if (lastId != null && lastId.startsWith("AHMEMBER-")) {
					next = Long.parseLong(lastId.substring(9)) + 1;
				}
				familyId = String.format("AHMEMBER-%06d", next);
				member.setMemberId(familyId);
				member.setSuffix(1); // principal
			} else {
				member.setMemberId(familyId);
				member.setSuffix(i + 1);
			}

			// Construct fullName & accountName
			String initial = member.getIntial() != null ? member.getIntial() : "";
			String first = member.getFirstName() != null ? member.getFirstName() : "";
			String last = member.getLastName() != null ? member.getLastName() : "";
			member.setFullName((initial + " " + first + " " + last).trim());
			member.setAccountName((first + " " + last).trim());

			// Upload profile picture if exists
			MultipartFile file = profileFiles.get(String.valueOf(i));
			if (file != null && !file.isEmpty()) {
				try {
					String path = uploadProfile(file, member.getMemberId(), member.getFullName(), member.getEmail());
					member.setProfilePicture(path);
				} catch (IOException e) {
					throw new RuntimeException("Profile upload failed for member: " + member.getFullName());
				}
			}

			// Save member
			savedList.add(memberDetailsRepository.save(member));
		}

		return savedList;
	}

	private String uploadProfile(MultipartFile file, String memberId, String fullName, String email)
			throws IOException {
		// Base directory
		String baseDir = "C:/Quotation/";
		Path emailDir = Paths.get(baseDir, email);
		if (!Files.exists(emailDir)) {
			Files.createDirectories(emailDir);
		}

		String safeFullName = fullName.replaceAll("\\s+", "_");

		String originalName = Optional.ofNullable(file.getOriginalFilename()).filter(n -> !n.isEmpty())
				.orElse("file.jpg").replaceAll("\\s+", "_"); // replace spaces

		String fileName = memberId + "_" + safeFullName + "_" + System.currentTimeMillis() + "_" + originalName;

		Path filePath = emailDir.resolve(fileName);

		Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

		return "/quotation/" + email + "/" + fileName;
	}

	@Transactional
	public List<MemberDetails> saveOrUpdateMembers(
	        List<MemberDetails> members,
	        Map<String, MultipartFile> profileFiles,
	        String action) {

	    boolean isCreate = "create".equalsIgnoreCase(action);
	    List<MemberDetails> savedList = new ArrayList<>();
	    String familyId = null;
	    int maxSuffix = 0;

	    // Determine familyId and maxSuffix for edit
	    if (!isCreate) {
	        for (MemberDetails m : members) {
	            if (m.getId() != null && m.getMemberId() != null) {
	                familyId = m.getMemberId();
	                break;
	            }
	        }
	        if (familyId != null) {
	            List<MemberDetails> existingMembers = memberDetailsRepository.findByMemberId(familyId);
	            maxSuffix = existingMembers.stream().mapToInt(MemberDetails::getSuffix).max().orElse(0);
	        }
	    }

	    for (int i = 0; i < members.size(); i++) {
	        MemberDetails member = members.get(i);

	        // Handle creation/edit logic
	        if (isCreate) {
	            if (i == 0) {
	                String lastId = memberDetailsRepository.findMaxMemberId();
	                long next = 1;
	                if (lastId != null && lastId.startsWith("AHMEMBER-")) {
	                    next = Long.parseLong(lastId.substring(9)) + 1;
	                }
	                familyId = String.format("AHMEMBER-%06d", next);
	                member.setMemberId(familyId);
	                member.setSuffix(1);
	            } else {
	                member.setMemberId(familyId);
	                member.setSuffix(i + 1);
	            }
	        } else {
	            if (member.getId() != null) {
	                MemberDetails existing = memberDetailsRepository.findById(member.getId())
	                        .orElseThrow(() -> new IllegalArgumentException("Member not found: " + member.getId()));
	                member.setMemberId(existing.getMemberId());
	                member.setSuffix(existing.getSuffix());
	                member.setProfilePicture(existing.getProfilePicture());
	            } else {
	                maxSuffix++;
	                member.setMemberId(familyId);
	                member.setSuffix(maxSuffix);
	            }
	        }

	        // Construct full name and account name
	        member.setFullName(
	            ((member.getIntial() != null ? member.getIntial() : "") + " "
	            + (member.getFirstName() != null ? member.getFirstName() : "") + " "
	            + (member.getLastName() != null ? member.getLastName() : "")).trim()
	        );
	        member.setAccountName((member.getFirstName() + " " + member.getLastName()).trim());

	        // Handle profile file upload
	        MultipartFile file = profileFiles != null ? profileFiles.get(String.valueOf(i)) : null;
	        if (file != null && !file.isEmpty()) {
	            try {
	                String path = uploadProfile(file, member.getMemberId(), member.getFullName(), member.getEmail());
	                member.setProfilePicture(path);
	            } catch (IOException e) {
	                throw new RuntimeException("Profile upload failed for: " + member.getFullName(), e);
	            }
	        }

	        savedList.add(memberDetailsRepository.save(member));
	    }
	    
	    ObjectMapper mapper=new ObjectMapper();
	    
	    List<MemberDetails> memberDetails = savedList.stream()
	    	    .map(m -> {
	    	        MemberDetails copy = new ObjectMapper().convertValue(m, MemberDetails.class);
	    	        copy.setId(null);
	    	        copy.setMemberPremium(null);
	    	        return copy;
	    	        
	    	    })
	    	    .toList(); // 

	    
	    // --- Prepare minimal data for remote service ---
//	    List<MemberDetails> remoteMembers = savedList.stream()
//	        .map(m -> {
//	            MemberDetails copy = new MemberDetails();
//	            copy.setMemberId(m.getMemberId());
//	            copy.setSuffix(m.getSuffix());
//	            copy.setFullName(m.getFullName());
//	            copy.setMemberType(m.getMemberType());
//	            // Only include fields required by remote; do not include ID or proposal reference
//	            return copy;
//	        })
//	        .collect(Collectors.toList());

	    // Convert to JSON
//	    ObjectMapper mapper = new ObjectMapper();
//	    List<MemberDetails> remoteMembers = null;
	    String membersJson;
	    try {
	        membersJson = mapper.writeValueAsString(memberDetails);
	    } catch (JsonProcessingException e) {
	        throw new RuntimeException("Failed to serialize members for remote service", e);
	    }

	    // Call Feign client
	    proposalFiegnClient.saveOrUpdateMembers(membersJson, null, action); // files set to null if not needed remotely

	    return savedList;
	}


	
	
	
	
	
	
	

}

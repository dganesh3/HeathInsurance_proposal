package com.businessoptions.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.businessoptions.service.MemberDetailsService;
import com.businessoptions.entity.MemberDetails;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@RestController
@RequestMapping("/api/members")
public class MemberController {

	@Autowired
	private MemberDetailsService memberService;

	@PostMapping("/save-with-profiles")
	public ResponseEntity<?> saveMembersWithProfiles(@RequestParam("members") String membersJson,
			@RequestParam Map<String, MultipartFile> allFiles) {

		try {

			ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule())
					.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

			List<MemberDetails> members = Arrays.asList(mapper.readValue(membersJson, MemberDetails[].class));

			Map<String, MultipartFile> profileFiles = allFiles.entrySet().stream()
					.filter(e -> e.getKey().matches("\\d+"))
					.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

			List<MemberDetails> savedMembers = memberService.saveAllWithProfiles(members, profileFiles);

			return ResponseEntity.ok(savedMembers);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
		}
	}

	@PostMapping("/saveOrUpdate")
	public ResponseEntity<?> saveOrUpdateMembers(@RequestParam("members") String membersJson,
			@RequestParam Map<String, MultipartFile> allFiles, @RequestParam("action") String action) {

		try {
			ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule())
					.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

			// Deserialize members
			List<MemberDetails> members = Arrays.asList(mapper.readValue(membersJson, MemberDetails[].class));

			// Filter only numeric keys as profile files
			Map<String, MultipartFile> profileFiles = allFiles.entrySet().stream()
					.filter(e -> e.getKey().matches("\\d+"))
					.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

			// Save or update in service
			List<MemberDetails> savedMembers = memberService.saveOrUpdateMembers(members, profileFiles, action);

			return ResponseEntity.ok(savedMembers);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
		}
	}

}

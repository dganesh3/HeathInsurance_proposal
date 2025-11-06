package com.businessoptions.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.businessoptions.entity.*;
import com.businessoptions.repository.ProposalDetailsRepository;
import com.businessoptions.service.impl.OneService;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/proposal")
public class OneController {
	@Autowired
	private ProposalDetailsRepository proposalDetailsRepository;
	@Autowired
	private OneService oneService;
	
    @PostMapping(value = "/saveOrUpdateFullProposal", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProposalDetails> saveOrUpdateFullProposal(
            @RequestPart("proposal") String proposalJson,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @RequestParam String action) throws IOException {

        // 1️⃣ Convert JSON to ProposalDetails
        ObjectMapper mapper = new ObjectMapper();
        ProposalDetails proposal_UI = mapper.readValue(proposalJson, ProposalDetails.class);

        // 2️⃣ Load DB entity if edit
        ProposalDetails proposal_DB = null;
        if ("edit".equalsIgnoreCase(action) && proposal_UI.getId() != null) {
            proposal_DB = proposalDetailsRepository.findById(proposal_UI.getId()).orElse(null);
        }

        // 3️⃣ Map files to members by index (order must match Angular)
        if (files != null) {
            for (int i = 0; i < files.size(); i++) {
                if (i < proposal_UI.getMemberDetails().size() && files.get(i) != null) {
                    MultipartFile file = files.get(i);
                    MemberDetails member = proposal_UI.getMemberDetails().get(i);
                    String uploadedPath = oneService.uploadProfile(file, member.getMemberId(),
                                                                        member.getFullName(), member.getEmail());
                    member.setProfilePicture(uploadedPath);
                }
            }
        }

        // 4️⃣ Save proposal and related entities
        ProposalDetails saved = oneService.saveOrUpdateFullProposal(proposal_UI, proposal_DB, action);
        return ResponseEntity.ok(saved);
    }


}

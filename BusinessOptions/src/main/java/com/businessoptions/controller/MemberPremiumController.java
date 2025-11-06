package com.businessoptions.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.businessoptions.repository.MemberDetailsRepository;
import com.businessoptions.service.MemberPremiumService;
import com.businessoptions.entity.MemberDetails;
import com.businessoptions.entity.MemberPremium;

@RestController
@RequestMapping("/api/MemberPremium")
public class MemberPremiumController {
	
	@Autowired
	private MemberPremiumService memberPremiumService;
	
	private MemberDetailsRepository memberDetailsRepository;
	
	@PostMapping("/saveMemberPremium")
	public ResponseEntity<MemberPremium> saveMemberPremium(@RequestBody MemberPremium memberPremium) {

	    // Optional: Ensure memberDetails exists in DB
	    if (memberPremium.getMemberDetails() != null && memberPremium.getMemberDetails().getId() != null) {
	        MemberDetails member = memberDetailsRepository.findById(memberPremium.getMemberDetails().getId())
	                .orElseThrow(() -> new RuntimeException("Member not found"));
	        memberPremium.setMemberDetails(member);
	    }

	    // Directly save the incoming object
	    MemberPremium saved = memberPremiumService.saveMemberPremium(memberPremium);
	    return ResponseEntity.ok(saved);
	}

	@PostMapping("/saveMemberPremiumsBulk")
	public ResponseEntity<List<MemberPremium>> saveMemberPremiumsBulk(@RequestBody List<MemberPremium> premiums) {
	    List<MemberPremium> saved = memberPremiumService.saveAll(premiums);
	    return ResponseEntity.ok(saved);
	}

	
	@GetMapping("/{id}")
	public ResponseEntity<MemberPremium> getMemberPremiumById(@PathVariable Integer id) {
		MemberPremium memberPremium= memberPremiumService.getMemberPremiumById(id);
		return ResponseEntity.ok(memberPremium);
	}
	
	
	 @PostMapping("/saveOrUpdate")
	    public ResponseEntity<?> saveOrUpdatePremiums(
	            @RequestBody List<MemberPremium> premiums,
	            @RequestParam("action") String action) {

	        try {
	            List<MemberPremium> savedPremiums = memberPremiumService.saveOrUpdatePremiums(premiums, action);
	            HttpStatus status = "create".equalsIgnoreCase(action) ? HttpStatus.CREATED : HttpStatus.OK;
	            return ResponseEntity.status(status).body(savedPremiums);

	        } catch (Exception e) {
	            e.printStackTrace();
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                    .body("Failed to " + action + " premiums: " + e.getMessage());
	        }
	    }

}

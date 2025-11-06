package com.insurance.proposal.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.commonModule.entities.MemberDetails;
import com.commonModule.entities.MemberPremium;
import com.commonModule.entities.ProposalDetails;
import com.commonModule.entities.ProposalFinalPremium;
import com.insurance.proposal.service.ProposalService;

import jakarta.transaction.Transactional;

@RestController
@RequestMapping("/api/client")
public class ProposalController {

	@Autowired
	private ProposalService proposalService;

	@PostMapping("/saveOrUpdateProposal")
	@Transactional
	public ResponseEntity<ProposalDetails> saveOrUpdateProposal(@RequestBody ProposalDetails proposal,
			@RequestParam String action) {

		ProposalDetails savedProposal = proposalService.saveOrUpdateProposal(proposal, action);
		return ResponseEntity.ok(savedProposal);
	}

	@PostMapping("/saveOrUpdateFinalPremium")
	@Transactional
	public ResponseEntity<ProposalFinalPremium> saveOrUpdateFinalPremium(@RequestBody ProposalFinalPremium premium,
			@RequestParam String action) {

		ProposalFinalPremium savedPremium = proposalService.saveOrUpdateFinalPremium(premium, action);
		return ResponseEntity.ok(savedPremium);
	}

	@PostMapping("/saveOrUpdateMemberPremiums")
	@Transactional
	public ResponseEntity<List<MemberPremium>> saveOrUpdateMemberPremiums(@RequestBody List<MemberPremium> premiums,
			@RequestParam String action) {

		List<MemberPremium> savedPremiums = proposalService.saveOrUpdateMemberPremiums(premiums, action);
		return ResponseEntity.ok(savedPremiums);
	}

	@PostMapping("/saveOrUpdateMembers")
	@Transactional
	public ResponseEntity<List<MemberDetails>> saveOrUpdateMembers(@RequestParam("membersJson") String membersJson,
			@RequestParam(required = false) Map<String, MultipartFile> files, @RequestParam String action) {

		List<MemberDetails> savedMembers = proposalService.saveOrUpdateMembers(membersJson, files, action);
		return ResponseEntity.ok(savedMembers);
	}
	
	@PostMapping("/saveOrUpdateFullProposal")
    public ResponseEntity<ProposalDetails> saveOrUpdateFullProposal(
            @RequestBody ProposalDetails proposal,
            @RequestParam String action) {

        try {
            // You don’t actually need 'action' here because the service checks proposalID
            ProposalDetails savedProposal = proposalService.saveOrUpdateFullProposal(proposal,action);
            return ResponseEntity.ok(savedProposal);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }
}

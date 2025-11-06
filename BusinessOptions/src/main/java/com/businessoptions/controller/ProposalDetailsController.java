package com.businessoptions.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.businessoptions.service.ProposalDetailsService;
import com.businessoptions.entity.ProposalDetails;
import com.businessoptions.entity.ProposalFinalPremium;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/proposal")
public class ProposalDetailsController {

	@Autowired
	private ProposalDetailsService proposalDetailsService;

	@PostMapping("/details")
	public ResponseEntity<ProposalDetails> saveProposalDetails(@RequestBody ProposalDetails proposalDetails) {

		ProposalDetails saved = proposalDetailsService.saveProposalDetails(proposalDetails);
		return ResponseEntity.ok(saved);
	}

	@PostMapping("/final-premium/{proposalId}")
	public ResponseEntity<ProposalFinalPremium> saveProposalFinalPremium(@PathVariable Integer proposalId,
			@RequestBody ProposalFinalPremium proposalFinalPremium) {
		ProposalFinalPremium savedPremium = proposalDetailsService.saveProposalFinalPremium(proposalId,
				proposalFinalPremium);
		return ResponseEntity.ok(savedPremium);
	}

	@GetMapping("/getProposal/{id}")
	public ResponseEntity<ProposalDetails> getProposalDetailsById(@PathVariable Integer id) {

		return ResponseEntity.ok(proposalDetailsService.getProposalDetailsById(id));
	}

	@GetMapping
	public List<ProposalDetails> getAllProposalDetails() {
		return proposalDetailsService.getAllProposalDetails();
	}

	@PostMapping("/saveOrUpdateProposal")
	public ResponseEntity<?> saveOrUpdateProposal(@RequestBody ProposalDetails proposal_UI,
			@RequestParam("action") String action) {

		try {
			ProposalDetails proposal_DB = null;

			if ("edit".equalsIgnoreCase(action)) {
				if (proposal_UI.getId() == null) {
					return ResponseEntity.status(HttpStatus.BAD_REQUEST)
							.body("Proposal ID is required for edit action.");
				}
				proposal_DB = proposalDetailsService.getProposalDetailsById(proposal_UI.getId());
				if (proposal_DB == null) {
					return ResponseEntity.status(HttpStatus.NOT_FOUND)
							.body("Proposal not found with ID: " + proposal_UI.getId());
				}
			}

			ProposalDetails savedProposal = proposalDetailsService.saveOrUpdateProposal(proposal_UI, proposal_DB,
					action);

			HttpStatus status = action.equalsIgnoreCase("create") ? HttpStatus.CREATED : HttpStatus.OK;
			return ResponseEntity.status(status).body(savedProposal);

		} catch (Exception e) {
			e.printStackTrace(); // ❗ For production, replace with proper logger
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to " + action + " proposal: " + e.getMessage());
		}
	}

	@PostMapping("/saveOrUpdateFinalPremium")
	public ResponseEntity<?> saveOrUpdateFinalPremium(@RequestParam("proposalDetailsId") Integer proposalDetailsId,
			@RequestBody ProposalFinalPremium premium_UI, @RequestParam("action") String action) {

		try {
			// Call service method — service now handles create vs edit internally
			ProposalFinalPremium savedPremium = proposalDetailsService
					.saveOrUpdateProposalFinalPremium(proposalDetailsId, premium_UI, action);

			HttpStatus status = "create".equalsIgnoreCase(action) ? HttpStatus.CREATED : HttpStatus.OK;
			return ResponseEntity.status(status).body(savedPremium);

		} catch (IllegalArgumentException ex) {
			// Bad request (proposalDetails not found)
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
		} catch (Exception e) {
			e.printStackTrace(); // Replace with logger in production
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to " + action + " premium: " + e.getMessage());
		}
	}

	@GetMapping("/paged")
	public Page<ProposalDetails> getPagedProposals(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return proposalDetailsService.getProposals(page, size);
	}

	@GetMapping("/pagination")
	public ResponseEntity<Map<String, Object>> getPagedProposals(@RequestParam int page, @RequestParam int size,
			@RequestParam(required = false) String search) {

		Page<ProposalDetails> pageProposals = proposalDetailsService.getProposals(page, size, search);

		Map<String, Object> response = new HashMap<>();
		response.put("content", pageProposals.getContent());
		response.put("totalElements", pageProposals.getTotalElements());
		response.put("totalPages", pageProposals.getTotalPages());
		response.put("currentPage", pageProposals.getNumber());

		return ResponseEntity.ok(response);
	}

}

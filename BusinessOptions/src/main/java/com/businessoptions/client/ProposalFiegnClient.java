package com.businessoptions.client;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.businessoptions.entity.*;

@FeignClient(name = "health-insurance-proposal", url = "http://localhost:8090")
public interface ProposalFiegnClient {

	@PostMapping("/api/client/saveOrUpdateProposal")
	public ResponseEntity<ProposalDetails> saveOrUpdateProposal(@RequestBody ProposalDetails proposal,
			@RequestParam String action);

	@PostMapping("/api/client/saveOrUpdateFinalPremium")
	public ResponseEntity<ProposalFinalPremium> saveOrUpdateFinalPremium(@RequestBody ProposalFinalPremium premium,
			@RequestParam String action);

	@PostMapping("/api/client/saveOrUpdateMemberPremiums")
	public ResponseEntity<List<MemberPremium>> saveOrUpdateMemberPremiums(@RequestBody List<MemberPremium> premiums,
			@RequestParam String action);

	@PostMapping("/api/client/saveOrUpdateMembers")
	public ResponseEntity<List<MemberDetails>> saveOrUpdateMembers(@RequestParam("membersJson") String membersJson,
			@RequestParam(required = false) Map<String, MultipartFile> files, @RequestParam String action);
	
	
	@PostMapping("/api/client/saveOrUpdateFullProposal")
    public ResponseEntity<ProposalDetails> saveOrUpdateFullProposal(@RequestBody ProposalDetails proposal,
                                                                    @RequestParam (required = false) String action) ;
	
	
}

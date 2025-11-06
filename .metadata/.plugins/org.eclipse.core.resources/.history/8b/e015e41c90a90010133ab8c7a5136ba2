package com.businessoptions.entity;

import java.math.BigDecimal;

import com.businessoptions.entity.ProposalDetails;
import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class ProposalFinalPremium {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	private BigDecimal grandTotal;
	
	@OneToOne(cascade = CascadeType.REMOVE)
	@JoinColumn(name = "proposal_details_id",referencedColumnName = "id")
	@JsonBackReference("proposal-finalpremium")
	private ProposalDetails proposalDetails;

}

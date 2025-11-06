package com.businessoptions.entity;

import java.math.BigDecimal;

import com.businessoptions.entity.MemberDetails;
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

@Entity
@Getter
@Setter
public class MemberPremium {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String memberType;

	private String fullName;

	private BigDecimal premium;

	private BigDecimal total;

	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "member_id", referencedColumnName = "id", nullable = false)
	@JsonBackReference("member-memberPremium")
	private MemberDetails memberDetails;

}

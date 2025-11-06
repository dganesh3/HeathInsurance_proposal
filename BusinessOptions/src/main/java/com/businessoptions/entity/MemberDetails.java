package com.businessoptions.entity;

import java.time.LocalDate;
import java.util.Date;

import com.businessoptions.entity.MemberPremium;
import com.businessoptions.entity.ProposalDetails;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@Entity
public class MemberDetails {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	private String memberId; // AHMEMBER-000001

	private Integer suffix;// princepal-1
	private String memberType;
	private String intial;
	private String firstName;
	private String lastName;
	private String fullName;
	private String gender;
	 @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	 @Temporal(TemporalType.DATE)
	private Date dob;
	private Integer age;
	private Integer idNumber;
	private Integer pmIdentity;

	private String accountType;
	private String paymentMethod;
	private String bankName;
	private String branchName;
	private String accountName;
	private Long accountNumber;
	private String profilePicture;

	private String country;
	private String city;
	private String email;
	private String phone;
	private String code;
	private String relationship;
	private String maritalStatus;
	private Double height;
	private Double weight;
	private Double bmi;
	 @Transient
	private boolean deleted;
	
	@OneToOne(mappedBy = "memberDetails")
	@JsonManagedReference("member-memberPremium")
	private MemberPremium memberPremium;
	
	@ManyToOne
	@JoinColumn(name = "proposal_details_id",referencedColumnName = "id",nullable = false)
	@JsonBackReference("proposal-member")
	private ProposalDetails proposalDetails;

}

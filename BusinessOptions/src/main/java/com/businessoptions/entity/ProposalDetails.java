package com.businessoptions.entity;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import com.businessoptions.entity.MemberDetails;
import com.businessoptions.entity.Product;
import com.businessoptions.entity.ProposalFinalPremium;
import com.businessoptions.entity.Scheme;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class ProposalDetails {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String proposalID;

    private String planType;

    @OneToOne
    @JoinColumn(name = "product_id", referencedColumnName = "id") 
    private Product product;

    @OneToOne
    @JoinColumn(name = "scheme_id", referencedColumnName = "id") 
    private Scheme scheme;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Temporal(TemporalType.DATE)
    private Date effectiveDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Temporal(TemporalType.DATE)
    private Date expiryDate;

    private Integer days;

    private String currency;

    private String vipStatus;

    private String premiumSpecified;
    
    private String notes;
    
    @Transient
    private boolean deleted;

    @OneToMany(mappedBy = "proposalDetails", cascade = CascadeType.REMOVE)
    @JsonManagedReference("proposal-member")
    private List<MemberDetails> memberDetails;

    @OneToOne(mappedBy = "proposalDetails", cascade = CascadeType.ALL)
    @JsonManagedReference("proposal-finalpremium")
    private ProposalFinalPremium proposalFinalPremium;

}

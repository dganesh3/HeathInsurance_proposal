package com.businessoptions.entity;

import java.util.ArrayList;
import java.util.List;

import com.businessoptions.entity.Product;
import com.businessoptions.entity.ProductSchemePremium;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Scheme {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(unique = true, nullable = false)
	private String schemeCode;

	@Column(nullable = false)
	private String schemeName;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id", nullable = false)
	@JsonBackReference("product-scheme")
	private Product product;
	
	@OneToMany(mappedBy = "scheme",cascade = CascadeType.REMOVE)
	@JsonManagedReference("scheme-productSchemePremium")
	private List<ProductSchemePremium> productSchemePremiums=new ArrayList<>();
	
	
	

}

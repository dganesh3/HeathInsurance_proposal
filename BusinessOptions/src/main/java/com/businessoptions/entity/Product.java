package com.businessoptions.entity;

import java.util.ArrayList;
import java.util.List;

import com.businessoptions.entity.ProductSchemePremium;
import com.businessoptions.entity.Scheme;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Product 
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	@Column(unique = true, nullable = false)
	private String productId;
	@Column(unique = true, nullable = false)
	private String productName;
	private String productType;
	
	private String plansType;
	@OneToMany(mappedBy = "product",cascade = CascadeType.REMOVE)
	@JsonManagedReference("product-scheme")
	private List<Scheme> schemes=new ArrayList<>();
	
	@OneToMany(mappedBy = "product",cascade = CascadeType.REMOVE)
	@JsonManagedReference("product-schemepremium")
	private List<ProductSchemePremium> productSchemePremiums=new ArrayList<>();
	
	

}

package com.commonModule.entities;

import java.math.BigDecimal;

import com.commonModule.entities.Product;
import com.commonModule.entities.Scheme;
import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ProductSchemePremium 
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	private BigDecimal premium;
	
	private Integer fromAge;
	
	private Integer toAge;
	
	@ManyToOne
	@JoinColumn
	@JsonBackReference("product-schemepremium")
	private Product product;
	
	@ManyToOne
	@JoinColumn
	@JsonBackReference("scheme-productSchemePremium")
	private Scheme scheme;
	

}

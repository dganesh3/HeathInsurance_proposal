package com.businessoptions.controller;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.businessoptions.service.ProductSchemePremiumService;
import com.businessoptions.entity.Product;
import com.businessoptions.entity.ProductSchemePremium;

@RestController
@RequestMapping("/api/productSchemePremium")
public class ProductSchemePremiumController {
	
	@Autowired
	private ProductSchemePremiumService productSchemePremiumService;
	
	
	@PostMapping("/save")
	public ResponseEntity<ProductSchemePremium> savePremium(@RequestBody ProductSchemePremium productSchemePremium)
	{
		
		return ResponseEntity.ok(productSchemePremiumService.saveProductSchemePremium(productSchemePremium));
	}
	
	@GetMapping("/{id}")
	public Product getPremium(@PathVariable Integer id) {
		
		
		return productSchemePremiumService.getPremium(id);
	}
	
	@GetMapping("/getPremium/{productId}/{schemeId}")
	public BigDecimal findByPremiumByProductIdAndSchemeId(@PathVariable Integer productId,
			@PathVariable Integer schemeId) {
		return productSchemePremiumService.findByPremiumByProductIdAndSchemeId(productId, schemeId);
		
	}
	
	 @GetMapping("/getPremium")
	 public ResponseEntity<BigDecimal> findPremiumByProductSchemeAndAge(
	            @RequestParam Integer productId,
	            @RequestParam Integer schemeId,
	            @RequestParam Integer age) {

	        BigDecimal premium = productSchemePremiumService.findPremiumByProductSchemeAndAge(productId, schemeId, age);
	        return ResponseEntity.ok(premium);
	    }
	

}

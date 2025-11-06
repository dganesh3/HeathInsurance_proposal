package com.businessoptions.service.impl;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.businessoptions.repository.ProductSchmePremiumRepository;
import com.businessoptions.service.ProductSchemePremiumService;
import com.businessoptions.entity.Product;
import com.businessoptions.entity.ProductSchemePremium;

@Service
public class ProductSchemePremiumServiceImpl implements ProductSchemePremiumService {

	@Autowired
	private ProductSchmePremiumRepository premiumRepository;

	@Override
	public ProductSchemePremium saveProductSchemePremium(ProductSchemePremium schemePremium) {

		return premiumRepository.save(schemePremium);
	}

	@Override
	public Product getPremium(Integer id) {

		return premiumRepository.findByProduct(id);
	}

	@Override
	public BigDecimal findByPremiumByProductIdAndSchemeId(Integer productId, Integer schemeId) {
		if (productId != null && schemeId != null)
			return premiumRepository.findbyPremim(productId, schemeId);
		else
			throw new RuntimeException("id not found");
	}

	@Override
	public BigDecimal findPremiumByProductSchemeAndAge(Integer productId, Integer schemeId, Integer age) {
		BigDecimal premium = premiumRepository.findPremiumByProductSchemeAndAge(productId, schemeId, age);

		if (premium == null) {
			throw new IllegalArgumentException(String.format(
					"No premium found for Product ID: %d, Scheme ID: %d, and Age: %d", productId, schemeId, age));
		}

		return premium;
	}

}

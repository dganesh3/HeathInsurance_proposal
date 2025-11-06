package com.businessoptions.service;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.repository.query.Param;

import com.businessoptions.entity.Product;
import com.businessoptions.entity.ProductSchemePremium;

public interface ProductSchemePremiumService 
{
	
	ProductSchemePremium saveProductSchemePremium(ProductSchemePremium schemePremium);
	
	Product getPremium(Integer id);
	

	BigDecimal findByPremiumByProductIdAndSchemeId(Integer productId, Integer schemeId);
	
	BigDecimal findPremiumByProductSchemeAndAge(@Param("productId") Integer productId,
			@Param("schemeId") Integer schemeId, @Param("age") Integer age);

}

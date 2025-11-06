package com.businessoptions.service;

import java.util.List;

import org.springframework.data.repository.query.Param;

import com.businessoptions.entity.Bank;
import com.businessoptions.entity.Branch;
import com.businessoptions.entity.Product;
import com.businessoptions.entity.Scheme;

public interface ProductService 
{
	
	Product	saveProduct(Product product);
	
	List<Product> getAllProducts();

	List<Scheme> saveSchemesForProduct(Integer productId, List<Scheme> schemes);

	List<Scheme> getAllSchemes();
	List<Product> getProductsByPlansType(String plansType);
	
	//bank details
	
	Bank saveBank(Bank bank);
	
	List<Bank> getAllBanks();

	List<Branch> saveBranch(Integer bankId, List<Branch> branchs);
	List<String> findBranchNameByBankName(@Param("bankName") String bankName);
	List<String> findAllBankNames();
	
	
	//country && city details
	
	List<String> findCitiesByCountryName(String countryName);
	List<String> getAllCountries();

	
}

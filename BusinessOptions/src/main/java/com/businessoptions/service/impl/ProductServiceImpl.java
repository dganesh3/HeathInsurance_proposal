package com.businessoptions.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.businessoptions.repository.BankRepository;
import com.businessoptions.repository.BranchRepository;
import com.businessoptions.repository.CityRepository;
import com.businessoptions.repository.CountryRepository;
import com.businessoptions.repository.ProductRepository;
import com.businessoptions.repository.SchemeRepository;
import com.businessoptions.service.ProductService;
import com.businessoptions.entity.Bank;
import com.businessoptions.entity.Branch;
import com.businessoptions.entity.Product;
import com.businessoptions.entity.Scheme;

import jakarta.transaction.Transactional;
@Service
public class ProductServiceImpl implements ProductService{

	@Autowired
	private ProductRepository productRepository;
	
	@Autowired
	private SchemeRepository schemeRepository;
	@Autowired
	private BankRepository bankRepository;
	@Autowired
	private BranchRepository branchRepository;
	
	@Autowired
	private CountryRepository countryRepository;
	
	@Autowired
	private CityRepository cityRepository;
	
	
	@Override
	public Product saveProduct(Product product) {
		return productRepository.save(product);
	}

	@Override
	public List<Product> getAllProducts() {
		return productRepository.findAll();
	}
	@Override
	public List<Scheme> saveSchemesForProduct(Integer productId, List<Scheme> schemes) {
	    Product product = productRepository.findById(productId)
	            .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));

	    for (Scheme scheme : schemes) {
	        scheme.setProduct(product);
	    }

	    product.getSchemes().addAll(schemes);

	    return schemeRepository.saveAll(schemes);
	}
	@Override
	public List<Scheme> getAllSchemes(){
		return schemeRepository.findAll();
	}
	

	@Override
	public List<Product> getProductsByPlansType(String plansType) {
		  return productRepository.getProductsByPlansType(plansType);
	}

	@Override
	@Transactional
	public Bank saveBank(Bank bank) {
	   return bankRepository.save(bank);
	}

	@Override
	@Transactional
	public List<Branch> saveBranch(Integer bankId,List<Branch> branchs)
	{
		Bank bank=bankRepository.findById(bankId).
				orElseThrow(()->   new RuntimeException("Bank not found with the BankId : "+bankId));
		
		for(Branch branch:branchs)
		{
			branch.setBank(bank);
		}
		bank.getBranchs().addAll(branchs);
		return branchRepository.saveAll(branchs);
		
		
	}

	@Override  
	public List<Bank> getAllBanks() {
		return bankRepository.findAll();
	}

	@Override
	public List<String> findBranchNameByBankName(String bankName) {
		
		
		
		List<String> strings= branchRepository.findBranchNameByBankName(bankName);
		if(strings!=null)
			return strings;
		else
			throw new RuntimeException("bank name not dound "+bankName);
	}

	@Override
	public List<String> findAllBankNames() {
		return bankRepository.findAllBankNames();
	}

	
	
	//=====================country & City details =================================
	
	
	
	@Override
	public List<String> findCitiesByCountryName(String countryName) {
		if(countryName!=null)
			return cityRepository.findCitiesByCountryName(countryName);
		else
			throw new RuntimeException("countryName not found with the : "+countryName);
		
	}

	@Override
	public List<String> getAllCountries() {
		return countryRepository.getAllCountries();
	}
	
	

}

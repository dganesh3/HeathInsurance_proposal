package com.businessoptions.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.businessoptions.service.ProductService;
import com.businessoptions.entity.Bank;
import com.businessoptions.entity.Branch;
import com.businessoptions.entity.Product;
import com.businessoptions.entity.Scheme;

@RestController
@RequestMapping("/product")
//@CrossOrigin(origins = "http://localhost:4200")
public class ProductController 
{
	@Autowired
	private ProductService productService;	
	
	@PostMapping("/saveproduct")
	public ResponseEntity<Product> saveProduct(@RequestBody Product product) {
		return ResponseEntity.ok(productService.saveProduct(product));
	}
	
	@GetMapping("/getAllProducts")
	public List<Product> getAllProducts(){
		return productService.getAllProducts();
	}
	
	 @PostMapping("/{productId}/schemes")
	public ResponseEntity<List<Scheme>> saveSchemesForProduct(
	            @PathVariable Integer productId,
	            @RequestBody List<Scheme> schemes) {

	        List<Scheme> savedSchemes = productService.saveSchemesForProduct(productId, schemes);
	        return ResponseEntity.ok(savedSchemes);
	    }
	 
	 @GetMapping("/getAllSchemes")
	 public List<Scheme> getAllSchemes(){
		 return productService.getAllSchemes();
	 }
	 
	 @GetMapping("/plan/{plansType}")
	    public ResponseEntity<List<Product>> getProductsByPlan(@PathVariable String plansType) {
	        return ResponseEntity.ok(productService.getProductsByPlansType(plansType));
	    }
	 
	 @PostMapping("/bank/saveBank")
	 public ResponseEntity<Bank> saveBank(@RequestBody Bank bank) {
		 return ResponseEntity.ok(productService.saveBank(bank));
	 }
	 
	 @GetMapping("/bank/getAllBanks")
	 public List<Bank> getAllBanks() {
		return productService.getAllBanks();
	}
	 @PostMapping("/bank/{bankId}/saveBranch")
	 public ResponseEntity<List<Branch>> saveBranchByBankId(@PathVariable Integer bankId,@RequestBody List<Branch> branchs)
	 {
		 return ResponseEntity.ok(productService.saveBranch(bankId, branchs));
	 }
	 
	 @GetMapping("/branch/findBranchNameByBankName")
	 public List<String> findBranchNameByBankName(@RequestParam String bankName){
		 return productService.findBranchNameByBankName(bankName);
	 }
	 
	 @GetMapping("/bank/getAllBankNames")
	 public List<String> getAllBankNames()
	 {
		 return productService.findAllBankNames();
	 }
	 
	 

	 /* County And city
	 **/
	 
	 @GetMapping("/city/findCitiesByCountryName")
	 public ResponseEntity<List<String>> findCitiesByCountryName(@RequestParam String countryName){
		 return ResponseEntity.ok(productService.findCitiesByCountryName(countryName));
	 }
	 
	 @GetMapping("/country/getAllCountries")
	 public List<String> getAllCountries(){
		 return productService.getAllCountries();
	 }
	 
	 
	 
	 
	
}

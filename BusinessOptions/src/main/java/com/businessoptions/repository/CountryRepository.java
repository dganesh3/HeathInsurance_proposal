package com.businessoptions.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.businessoptions.entity.Country;

public interface CountryRepository extends JpaRepository<Country, Integer>{
	
	@Query("select c.code,c.countryName from Country c")
	List<String> getAllCountries();

}

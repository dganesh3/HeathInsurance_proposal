package com.businessoptions.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.businessoptions.entity.City;

public interface CityRepository extends JpaRepository<City, Integer>{
	
	
	
	@Query("select c.cityName from City c where c.country.countryName = :countryName")
	List<String> findCitiesByCountryName(@Param("countryName") String countryName);

}

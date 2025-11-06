package com.businessoptions.entity;

import java.util.ArrayList;
import java.util.List;

import com.businessoptions.entity.City;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Entity
public class Country {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	private String code;
	
	private String countryName;
	
	@OneToMany(mappedBy = "country",cascade = CascadeType.REMOVE)
	@JsonManagedReference
	private List<City> cities=new ArrayList<>();
}

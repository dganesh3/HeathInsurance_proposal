package com.businessoptions.entity;

import java.util.ArrayList;
import java.util.List;

import com.businessoptions.entity.Branch;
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
public class Bank 
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	private String bankId;
	private String bankName;
	
	@OneToMany(mappedBy = "bank",cascade = CascadeType.REMOVE)
	@JsonManagedReference
	private List<Branch> branchs=new ArrayList<>();

}

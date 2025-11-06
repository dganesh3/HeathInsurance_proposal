package com.businessoptions.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.businessoptions.entity.Bank;

public interface BankRepository extends JpaRepository<Bank, Integer> {
	
	@Query("select b.bankName from Bank b")
	List<String> findAllBankNames();

}

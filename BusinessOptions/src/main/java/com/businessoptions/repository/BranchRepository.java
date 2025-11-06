package com.businessoptions.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.businessoptions.entity.Branch;

public interface BranchRepository  extends JpaRepository<Branch, Integer>{

	@Query("select b.branchName from Branch b where b.bank.bankName = :bankName")
	List<String> findBranchNameByBankName(@Param("bankName") String bankName);
}

package com.businessoptions.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.businessoptions.vo.ComboTableVO;

public interface ComboTableRepo extends JpaRepository<ComboTableVO, Integer>{
	
  List<ComboTableVO> findByTableField(String tableField);

}

package com.businessoptions.service;

import java.util.List;

import com.businessoptions.vo.ComboTableVO;
import com.businessoptions.entity.Currency;

public interface CommonService 
{

	List<Currency> getAllCurrency();
	
	List<ComboTableVO> getAllTableFields();
	
	List<ComboTableVO> findByTableField(String tableField);
	
	ComboTableVO saveComboTableVO(ComboTableVO comboTableVO);

}

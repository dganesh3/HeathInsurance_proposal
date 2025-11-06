package com.businessoptions.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.businessoptions.repository.ComboTableRepo;
import com.businessoptions.repository.CurrencyRepository;
import com.businessoptions.service.CommonService;
import com.businessoptions.vo.ComboTableVO;
import com.businessoptions.entity.Currency;
@Service
public class CommonServiceImpl implements CommonService{

	@Autowired
	private CurrencyRepository currencyRepository;
	@Autowired
	private ComboTableRepo comboTableRepo;
	


	@Override
	public List<Currency> getAllCurrency() {
		return currencyRepository.findAll();
	}

	@Override
	public List<ComboTableVO> findByTableField(String tableField) {
		
		return comboTableRepo.findByTableField(tableField);
	}

	@Override
	public List<ComboTableVO> getAllTableFields() {
		
		return comboTableRepo.findAll();
	}

	@Override
	public ComboTableVO saveComboTableVO(ComboTableVO comboTableVO) {
		
		return comboTableRepo.save(comboTableVO);
	}

}

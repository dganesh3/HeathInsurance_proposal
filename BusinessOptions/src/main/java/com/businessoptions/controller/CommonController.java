package com.businessoptions.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.businessoptions.service.CommonService;
import com.businessoptions.vo.ComboTableVO;
import com.businessoptions.entity.Currency;

@RestController
@RequestMapping("/common")
//@CrossOrigin(origins = "http://localhost:4200")
public class CommonController 
{
	@Autowired
	private CommonService commonService;
	

	
	@GetMapping("/getAllCurrencies")
	public List<Currency> getAllCurrencies(){
		return commonService.getAllCurrency();
	}
	
	@GetMapping("/combotable/{tableField}")
	public List<ComboTableVO> findByTableField(@PathVariable String tableField){
		return commonService.findByTableField(tableField);
	}
	@GetMapping("/getComboData")
	public List<ComboTableVO> getComboData(){
		
		return commonService.getAllTableFields();
	}
	
	@PostMapping("/saveComboTableVO")
	public ResponseEntity<ComboTableVO> saveComboTableVO(@RequestBody ComboTableVO comboTableVO) {
		return ResponseEntity.ok(commonService.saveComboTableVO(comboTableVO));
	}

}

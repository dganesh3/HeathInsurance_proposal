package com.businessoptions.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.businessoptions.entity.Currency;

public interface CurrencyRepository extends JpaRepository<Currency, Integer> {

}

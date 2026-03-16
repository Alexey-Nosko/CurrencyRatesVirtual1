package com.idf.currencyratesvirtual1.service;

import com.idf.currencyratesvirtual1.model.CurrencyRate;
import com.idf.currencyratesvirtual1.repository.CurrencyRateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CurrencyRateService {

    private final CurrencyRateRepository repository;

    public BigDecimal calculateDelta(String code) {

        CurrencyRate nbkRate = repository.findByCodeAndSource(code, "NBK");

        CurrencyRate xeRate = repository.findByCodeAndSource(code, "XE");

        return nbkRate.getRate().subtract(xeRate.getRate());
    }
}

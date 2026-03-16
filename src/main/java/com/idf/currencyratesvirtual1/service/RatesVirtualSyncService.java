package com.idf.currencyratesvirtual1.service;

import com.idf.currencyratesvirtual1.adapter.NbkAdapter;
import com.idf.currencyratesvirtual1.adapter.XeAdapter;
import com.idf.currencyratesvirtual1.exeption.OptimisticLockException;
import com.idf.currencyratesvirtual1.model.CurrencyRate;
import com.idf.currencyratesvirtual1.repository.CurrencyRateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.retry.annotation.Retryable;
import org.springframework.retry.annotation.Backoff;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RatesVirtualSyncService {

    private final NbkAdapter nbkAdapter;
    private final XeAdapter xeAdapter;
    private final CurrencyRateRepository repository;
    private final CurrencyRateService currencyRateService;

    public BigDecimal syncAndCompare(String code) {
        try {
            var nbkNominalRate = nbkAdapter.fetchRate(code);
            BigDecimal nbkRate = nbkNominalRate.value()
                    .divide(nbkNominalRate.nominal(), 6, RoundingMode.HALF_UP);

            BigDecimal xeRate = xeAdapter.fetchRate(code);

            saveRate(code, nbkRate, "NBK");
            saveRate(code, xeRate, "XE");

            if (nbkRate == null || xeRate == null) {
                throw new IllegalStateException("Cannot calculate delta: one of sources is unavailable");
            }

            return currencyRateService.calculateDelta(code);
        } catch (IOException e) {
            throw new IllegalStateException("Error fetching rates from external sources", e);
        }
    }

    private int getVersionForSource(String code, String sourceId) {

        CurrencyRate rate = repository.findByCodeAndSource(code, sourceId);
        return (rate != null) ? rate.getVersion() : 0;
    }

    @Retryable(
            value = OptimisticLockException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 100, maxDelay = 1000, multiplier = 2)
    )
    public void saveRate(String code, BigDecimal rate, String sourceId) {

        int version = getVersionForSource(code, sourceId);
        CurrencyRate entity = new CurrencyRate(code, rate, sourceId, LocalDateTime.now(), version);
        repository.insertRate(entity);
    }
}

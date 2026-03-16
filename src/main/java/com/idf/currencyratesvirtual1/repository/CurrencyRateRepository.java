package com.idf.currencyratesvirtual1.repository;

import com.idf.currencyratesvirtual1.exeption.OptimisticLockException;
import com.idf.currencyratesvirtual1.model.CurrencyRate;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CurrencyRateRepository {

    private final JdbcTemplate jdbcTemplate;

    public CurrencyRate findByCodeAndSource(String code, String sourceId) {
        String sql = "SELECT code, rate, source_id, updated_at, version " +
                "FROM currency_rates WHERE code = ? AND source_id = ?";

        return jdbcTemplate.queryForObject(sql, new Object[]{code, sourceId}, (rs, rowNum) ->
                new CurrencyRate(
                        rs.getString("code"),
                        rs.getBigDecimal("rate"),
                        rs.getString("source_id"),
                        rs.getTimestamp("updated_at").toLocalDateTime(),
                        rs.getInt("version")
                )
        );
    }

    public void insertRate(CurrencyRate currencyRate) {
        String sql = "INSERT INTO currency_rates (code, rate, source_id, updated_at, version) " +
                "VALUES (?, ?, ?, NOW(), ?) " +
                "ON CONFLICT (code, source_id) DO UPDATE SET " +
                "rate = EXCLUDED.rate, " +
                "updated_at = NOW(), " +
                "version = currency_rates.version + 1 " +
                "WHERE currency_rates.version = EXCLUDED.version";

        int rowsUpdated = jdbcTemplate.update(sql, currencyRate.getCode(), currencyRate.getRate(),
                currencyRate.getSourceId(), currencyRate.getVersion());

        if (rowsUpdated == 0) {
            throw new OptimisticLockException("Version conflict occurred");
        }
    }
}

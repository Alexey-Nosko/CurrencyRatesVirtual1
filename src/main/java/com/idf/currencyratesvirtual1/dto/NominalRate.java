package com.idf.currencyratesvirtual1.dto;

import java.math.BigDecimal;

public record NominalRate(BigDecimal nominal, BigDecimal value) {
}

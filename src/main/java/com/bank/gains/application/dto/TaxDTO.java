package com.bank.gains.application.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record TaxDTO(
        BigDecimal tax
) {
    public TaxDTO(BigDecimal tax) {
        this.tax = tax.setScale(2, RoundingMode.HALF_UP);
    }
}

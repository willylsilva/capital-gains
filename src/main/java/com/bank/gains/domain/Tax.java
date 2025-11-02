package com.bank.gains.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Tax(
        BigDecimal tax
) {
    public Tax(BigDecimal tax) {
        this.tax = tax.setScale(2, RoundingMode.HALF_UP);
    }
}

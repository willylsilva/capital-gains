package com.bank.gains.domain;

import java.math.BigDecimal;

public record Tax(
        BigDecimal tax,
        String error
) {
}

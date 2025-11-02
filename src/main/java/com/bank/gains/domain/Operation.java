package com.bank.gains.domain;

import java.math.BigDecimal;

public record Operation(
        String operation,
        BigDecimal unitCost,
        int quantity
) {

    public boolean isBuy() {
        return "buy".equalsIgnoreCase(operation);
    }

}
package com.bank.gains.domain;

import java.math.BigDecimal;

public record State(
        BigDecimal totalCost,
        int totalQuantity,
        BigDecimal accumulatedLoss // negativo = prejuízo acumulado
) {
    public static State empty() {
        return new State(BigDecimal.ZERO, 0, BigDecimal.ZERO);
    }
}
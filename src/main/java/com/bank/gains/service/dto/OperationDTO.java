package com.bank.gains.service.dto;

import java.math.BigDecimal;

public record OperationDTO(
        String operation,
        BigDecimal unitCost,
        int quantity
) {
}

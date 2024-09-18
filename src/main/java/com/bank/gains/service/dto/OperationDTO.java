package com.bank.gains.service.dto;

public record OperationDTO(
        String operation,
        double unitCost,
        int quantity
) {
}

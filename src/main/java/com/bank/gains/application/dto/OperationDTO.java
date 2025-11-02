package com.bank.gains.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record OperationDTO(
        String operation,
        @JsonProperty("unit-cost") BigDecimal unitCost,
        int quantity
) {
}
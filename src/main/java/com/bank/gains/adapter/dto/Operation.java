package com.bank.gains.adapter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Operation(
        String operation,
        @JsonProperty("unit-cost")
        double unitCost,
        int quantity
) {
}

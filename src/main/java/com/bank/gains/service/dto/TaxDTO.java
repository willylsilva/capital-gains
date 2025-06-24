package com.bank.gains.service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TaxDTO(
        BigDecimal tax,
        String error
) {
}

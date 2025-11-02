package com.bank.gains.factory;

import com.bank.gains.application.dto.OperationDTO;

import java.math.BigDecimal;

public class ProcessorFactory {

    public static OperationDTO createBuyOperation() {
        return new OperationDTO("buy", BigDecimal.valueOf(10.00), 100);
    }

    public static OperationDTO createSellOperation() {
        return new OperationDTO("sell", BigDecimal.valueOf(10.00), 50);
    }
}

package com.bank.gains.domain;

import com.bank.gains.service.dto.OperationDTO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class Processor {

    private static final String SELL = "sell";
    private static final String BUY = "buy";
    private BigDecimal profit;
    private BigDecimal totalCost;
    private int totalQuantity;
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);
    private static final BigDecimal LIMIT_VALUE = BigDecimal.valueOf(20000);
    private static final BigDecimal TAX = BigDecimal.valueOf(0.20);

    public Processor() {
        this.totalCost = BigDecimal.ZERO;
        this.totalQuantity = 0;
        this.profit = BigDecimal.ZERO;
    }

    public List<Tax> tax(List<OperationDTO> dto) {
        var taxes = new ArrayList<Tax>();

        dto.forEach(it -> {
            if (BUY.equals(it.operation())) {
                totalCost = totalCost.add(it.unitCost().multiply(BigDecimal.valueOf(it.quantity())));
                totalQuantity += it.quantity();
                taxes.add(new Tax(ZERO));
            } else if (SELL.equals(it.operation())) {

                BigDecimal weightedAvgCost = totalCost.divide(BigDecimal.valueOf(totalQuantity), RoundingMode.HALF_UP);
                BigDecimal currentProfit = it.unitCost().subtract(weightedAvgCost).multiply(BigDecimal.valueOf(it.quantity()));
                profit = profit.add(currentProfit);

                BigDecimal saleValue = it.unitCost().multiply(BigDecimal.valueOf(it.quantity()));
                if (saleValue.compareTo(LIMIT_VALUE) > 0) {
                    if (profit.compareTo(BigDecimal.ZERO) > 0) {
                        BigDecimal taxValue = profit.multiply(TAX).setScale(2, RoundingMode.HALF_UP);
                        taxes.add(new Tax(taxValue));
                        profit = BigDecimal.ZERO;
                    } else {
                        taxes.add(new Tax(ZERO));
                    }
                } else {
                    taxes.add(new Tax(ZERO));
                }

                totalQuantity -= it.quantity();
                totalCost = totalCost.subtract(weightedAvgCost.multiply(BigDecimal.valueOf(it.quantity())));
            }
        });

        profit = BigDecimal.ZERO;

        return taxes;
    }
}
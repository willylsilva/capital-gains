package com.bank.gains.domain;

import com.bank.gains.service.dto.OperationDTO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.IllegalFormatWidthException;
import java.util.List;

public class Processor {

    private static final String SELL = "sell";
    private BigDecimal profit;
    private BigDecimal totalCost;
    private int totalQuantity;
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    private static final BigDecimal LIMIT_VALUE = BigDecimal.valueOf(20000);
    private static final BigDecimal TAX = BigDecimal.valueOf(0.20);

    public Processor() {
        reset();
    }

    // 1 - Transformar a lista em string
    // 2 - Objeto com 2 atributos, tax, error
    // 3 - 2 Objetos diferentes


    public List<Tax> tax(List<OperationDTO> dto) {
        var taxes = new ArrayList<Tax>();

        dto.forEach(it -> {
            if (SELL.equals(it.operation())) {
                try {
                    var tax = processSell(it);
                    taxes.add(new Tax(tax, null));
                } catch (IllegalArgumentException e) {
                    taxes.add(new Tax(null, e.getMessage()));
                }
            } else {
                processBuy(it);
                taxes.add(new Tax(ZERO, null));
            }
        });

        reset();
        return taxes;
    }

    private void processBuy(OperationDTO buy) {
        totalCost = totalCost.add(buy.unitCost().multiply(BigDecimal.valueOf(buy.quantity())));
        totalQuantity += buy.quantity();
    }

    private void checkQuantity(int quantity) {
        if (this.totalQuantity < quantity) {
            throw new IllegalArgumentException("Can't sell more stocks than you have");
        }
    }

    private BigDecimal processSell(OperationDTO sell) {
        checkQuantity(sell.quantity());

        var weightedAvgCost = totalCost.divide(BigDecimal.valueOf(totalQuantity), RoundingMode.HALF_UP);
        var currentProfit = sell.unitCost().subtract(weightedAvgCost).multiply(BigDecimal.valueOf(sell.quantity()));

        profit = profit.add(currentProfit);

        var taxValue = ZERO;
        var saleValue = sell.unitCost().multiply(BigDecimal.valueOf(sell.quantity()));

        if (saleValue.compareTo(LIMIT_VALUE) > 0) {
            if (profit.compareTo(BigDecimal.ZERO) > 0) {
                taxValue = profit.multiply(TAX).setScale(2, RoundingMode.HALF_UP);
                profit = BigDecimal.ZERO;
            }
        }

        totalAfterSell(sell, weightedAvgCost);

        return taxValue;
    }

    private void totalAfterSell(OperationDTO sell, BigDecimal weightedAvgCost) {
        totalQuantity -= sell.quantity();
        totalCost = totalCost.subtract(weightedAvgCost.multiply(BigDecimal.valueOf(sell.quantity())));
    }

    private void reset() {
        this.totalCost = BigDecimal.ZERO;
        this.totalQuantity = 0;
        this.profit = BigDecimal.ZERO;
    }
}

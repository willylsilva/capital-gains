package com.bank.gains.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class Processor {

    private static final BigDecimal LIMIT_VALUE = BigDecimal.valueOf(20000);
    private static final BigDecimal TAX_RATE = BigDecimal.valueOf(0.20);

    private BigDecimal totalCost = BigDecimal.ZERO;
    private int totalQuantity = 0;
    private BigDecimal accumulatedProfit = BigDecimal.ZERO;

    public List<Tax> calculate(List<Operation> operations) {
        var result = new ArrayList<Tax>();

        for (Operation op : operations) {
            if (op.isBuy()) {
                processBuy(op);
                result.add(new Tax(BigDecimal.ZERO));
            } else {
                var tax = processSell(op);
                result.add(new Tax(tax));
            }
        }

        return result;
    }

    private void processBuy(Operation buy) {
        totalCost = totalCost.add(buy.unitCost().multiply(BigDecimal.valueOf(buy.quantity())));
        totalQuantity += buy.quantity();
    }

    private BigDecimal processSell(Operation sell) {
        var quantity = BigDecimal.valueOf(sell.quantity());
        var avg = totalCost.divide(BigDecimal.valueOf(totalQuantity), 2, RoundingMode.HALF_UP);

        var saleValue = sell.unitCost().multiply(quantity);
        var currentProfit = sell.unitCost().subtract(avg).multiply(quantity);

        BigDecimal tax = BigDecimal.ZERO;

        if (saleValue.compareTo(LIMIT_VALUE) <= 0) {
            // Sale up to 20k
            if (currentProfit.signum() < 0) {
                accumulatedProfit = accumulatedProfit.add(currentProfit);
            }
        } else {
            // Sale above 20k
            accumulatedProfit = accumulatedProfit.add(currentProfit);

            if (accumulatedProfit.compareTo(BigDecimal.ZERO) > 0) {
                tax = accumulatedProfit.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
                accumulatedProfit = BigDecimal.ZERO;
            }
        }

        // Update position
        totalQuantity -= sell.quantity();
        totalCost = totalCost.subtract(avg.multiply(quantity));

        return tax;
    }
}

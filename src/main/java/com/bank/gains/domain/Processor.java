package com.bank.gains.domain;

import com.bank.gains.service.dto.OperationDTO;

import java.util.ArrayList;
import java.util.List;

public class Processor {

    private double totalBuyCost = 0;
    private int totalBuyQuantity = 0;
    private static final String SELL = "sell";
    private static final String BUY = "buy";

    public Processor() {
        this.totalBuyCost = 0;
        this.totalBuyQuantity = 0;
    }

    public List<Tax> tax(List<OperationDTO> dto) {
        var taxes = new ArrayList<Tax>();

        dto.forEach(operation -> {
            if (BUY.equals(operation.operation())) {
                totalBuyCost += operation.unitCost() * operation.quantity();
                totalBuyQuantity += operation.quantity();
                taxes.add(new Tax(0));
            } else if (SELL.equals(operation.operation())) {

                double weightedAverageCost = totalBuyCost / totalBuyQuantity;
                double profit = (operation.unitCost() - weightedAverageCost) * operation.quantity();

                if (operation.quantity() * operation.unitCost() > 20000) {
                    if (profit < 0) {
                        taxes.add(new Tax(0));
                    } else {
                        taxes.add(new Tax(profit * 20 / 100));
                    }
                } else {
                    taxes.add(new Tax(0));
                }

                totalBuyQuantity -= operation.quantity();
                totalBuyCost -= weightedAverageCost * operation.quantity();
            }
        });

        return taxes;
    }
}

package com.bank.gains.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class Processor {

    private static final BigDecimal LIMIT_VALUE = BigDecimal.valueOf(20000);
    private static final BigDecimal TAX_RATE = BigDecimal.valueOf(0.20);

    public List<Tax> calculate(List<Operation> operations) {
        var taxes = new ArrayList<Tax>(operations.size());
        State state = State.empty();

        for (Operation op : operations) {
            var result = applyOperation(state, op);
            taxes.add(new Tax(result.tax()));
            state = result.state();
        }

        return taxes;
    }

    private OperationResult applyOperation(State state, Operation op) {
        if (op.isBuy()) {
            return applyBuy(state, op);
        }
        return applySell(state, op);
    }

    private OperationResult applyBuy(State state, Operation buy) {
        BigDecimal quantity = BigDecimal.valueOf(buy.quantity());
        BigDecimal newCost = state.totalCost().add(buy.unitCost().multiply(quantity));
        int newQuantity = state.totalQuantity() + buy.quantity();

        return new OperationResult(
                BigDecimal.ZERO,
                new State(newCost, newQuantity, state.accumulatedLoss())
        );
    }

    private OperationResult applySell(State state, Operation sell) {
        BigDecimal quantity = BigDecimal.valueOf(sell.quantity());

        BigDecimal averageCost = state.totalCost()
                .divide(BigDecimal.valueOf(state.totalQuantity()), 2, RoundingMode.HALF_UP);

        BigDecimal saleValue = sell.unitCost().multiply(quantity);
        BigDecimal profit = sell.unitCost().subtract(averageCost).multiply(quantity);

        BigDecimal accLoss = state.accumulatedLoss();
        BigDecimal tax = BigDecimal.ZERO;

        if (saleValue.compareTo(LIMIT_VALUE) <= 0) {
            // Sale up to 20k
            if (profit.signum() < 0) {
                accLoss = accLoss.add(profit);
            }
        } else {
            // Sale above 20k
            accLoss = accLoss.add(profit);

            if (accLoss.compareTo(BigDecimal.ZERO) > 0) {
                tax = accLoss.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
                accLoss = BigDecimal.ZERO;
            }
        }

        BigDecimal newCost = state.totalCost().subtract(averageCost.multiply(quantity));
        int newQuantity = state.totalQuantity() - sell.quantity();

        if (newQuantity == 0) {
            newCost = BigDecimal.ZERO;
        }

        return new OperationResult(
                tax,
                new State(newCost, newQuantity, accLoss)
        );
    }

    private record OperationResult(BigDecimal tax, State state) {
    }
}
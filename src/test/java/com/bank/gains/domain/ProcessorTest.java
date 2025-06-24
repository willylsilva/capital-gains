package com.bank.gains.domain;

import com.bank.gains.service.dto.OperationDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProcessorTest {

    private Processor processor;

    @BeforeEach
    void setUp() {
        processor = new Processor();
    }

    @Test
    void shouldNoTaxWhenSellUnderLimit() {
        var processor = new Processor();
        var operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(5.00), 1000),
                new OperationDTO("sell", BigDecimal.valueOf(10.00), 1000)
        );
        var taxes = processor.tax(operations);
        assertEquals(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), taxes.get(1).tax());
    }

    @Test
    void shouldReturnErrorWhenSoldMoreThanYouHave() {
        var processor = new Processor();
        var operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(5.00), 1000),
                new OperationDTO("sell", BigDecimal.valueOf(10.00), 2000)
        );

        var taxes = processor.tax(operations);
        assertEquals(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), taxes.get(0).tax());
        assertEquals("Can't sell more stocks than you have", taxes.get(1).error());
    }

    @Test
    void shouldNoTaxOnHighProfitWhenSellUnderLimit() {
        var processor = new Processor();
        var operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(1.00), 1000),
                new OperationDTO("sell", BigDecimal.valueOf(30.00), 600)
        );
        var taxes = processor.tax(operations);
        assertEquals(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), taxes.get(1).tax());
    }

    @Test
    void shouldNoTaxOnLoss() {
        var processor = new Processor();
        var operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(50.00), 500),
                new OperationDTO("sell", BigDecimal.valueOf(30.00), 500)
        );
        var taxes = processor.tax(operations);
        assertEquals(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), taxes.get(1).tax());
    }

    @Test
    void shouldNoTaxOnMultipleSellsUnderLimit() {
        var processor = new Processor();
        var operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(10.00), 500),
                new OperationDTO("sell", BigDecimal.valueOf(15.00), 200),
                new OperationDTO("sell", BigDecimal.valueOf(15.00), 300)
        );
        var taxes = processor.tax(operations);
        assertEquals(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), taxes.get(1).tax());
        assertEquals(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), taxes.get(2).tax());
    }

    @Test
    void shouldTaxAfterLossAndProfit() {
        var processor = new Processor();
        var operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(50.00), 500),
                new OperationDTO("sell", BigDecimal.valueOf(30.00), 500),
                new OperationDTO("buy", BigDecimal.valueOf(10.00), 1000),
                new OperationDTO("sell", BigDecimal.valueOf(50.00), 1000)
        );
        var taxes = processor.tax(operations);
        assertEquals(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), taxes.get(1).tax());
        assertEquals(BigDecimal.valueOf(6000.00).setScale(2, RoundingMode.HALF_UP), taxes.get(3).tax());
    }

    @Test
    void shouldTaxOnMultipleSalesOverLimit() {
        var processor = new Processor();
        var operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(10.00), 2000),
                new OperationDTO("sell", BigDecimal.valueOf(30.00), 1000),
                new OperationDTO("sell", BigDecimal.valueOf(30.00), 1000)
        );
        var taxes = processor.tax(operations);
        assertEquals(BigDecimal.valueOf(4000.00).setScale(2, RoundingMode.HALF_UP), taxes.get(1).tax());
        assertEquals(BigDecimal.valueOf(4000.00).setScale(2, RoundingMode.HALF_UP), taxes.get(2).tax());
    }


    @Test
    void shouldTestCase1() {
        List<OperationDTO> operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(10.00), 100),
                new OperationDTO("sell", BigDecimal.valueOf(15.00), 50),
                new OperationDTO("sell", BigDecimal.valueOf(15.00), 50)
        );

        List<Tax> taxes = processor.tax(operations);
        assertEquals(3, taxes.size());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(0).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(1).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(2).tax());
    }

    @Test
    void shouldTestCase2() {
        List<OperationDTO> operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(10.00), 10000),
                new OperationDTO("sell", BigDecimal.valueOf(20.00), 5000),
                new OperationDTO("sell", BigDecimal.valueOf(5.00), 5000)
        );

        List<Tax> taxes = processor.tax(operations);
        assertEquals(3, taxes.size());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(0).tax());
        assertEquals(BigDecimal.valueOf(10000.00).setScale(2, RoundingMode.HALF_UP), taxes.get(1).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(2).tax());
    }

    @Test
    void shouldTestCase3() {
        List<OperationDTO> operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(10.00), 10000),
                new OperationDTO("sell", BigDecimal.valueOf(5.00), 5000),
                new OperationDTO("sell", BigDecimal.valueOf(20.00), 3000)
        );

        List<Tax> taxes = processor.tax(operations);
        assertEquals(3, taxes.size());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(0).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(1).tax());
        assertEquals(BigDecimal.valueOf(1000.00).setScale(2, RoundingMode.HALF_UP), taxes.get(2).tax());
    }

    @Test
    void shouldTestCase4() {
        List<OperationDTO> operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(10.00), 10000),
                new OperationDTO("buy", BigDecimal.valueOf(25.00), 5000),
                new OperationDTO("sell", BigDecimal.valueOf(15.00), 10000)
        );

        List<Tax> taxes = processor.tax(operations);
        assertEquals(3, taxes.size());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(0).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(1).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(2).tax());
    }

    @Test
    void shouldTestCase5() {
        List<OperationDTO> operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(10.00), 10000),
                new OperationDTO("buy", BigDecimal.valueOf(25.00), 5000),
                new OperationDTO("sell", BigDecimal.valueOf(15.00), 10000),
                new OperationDTO("sell", BigDecimal.valueOf(25.00), 5000)
        );

        List<Tax> taxes = processor.tax(operations);
        assertEquals(4, taxes.size());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(0).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(1).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(2).tax());
        assertEquals(BigDecimal.valueOf(10000.00).setScale(2, RoundingMode.HALF_UP), taxes.get(3).tax());
    }

    @Test
    void shouldTestCase6() {
        List<OperationDTO> operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(10.00), 10000),
                new OperationDTO("sell", BigDecimal.valueOf(2.00), 5000),
                new OperationDTO("sell", BigDecimal.valueOf(20.00), 2000),
                new OperationDTO("sell", BigDecimal.valueOf(20.00), 2000),
                new OperationDTO("sell", BigDecimal.valueOf(25.00), 1000)
        );

        List<Tax> taxes = processor.tax(operations);
        assertEquals(5, taxes.size());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(0).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(1).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(2).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(3).tax());
        assertEquals(BigDecimal.valueOf(3000.00).setScale(2, RoundingMode.HALF_UP), taxes.get(4).tax());
    }

    @Test
    void shouldTestCase7() {
        List<OperationDTO> operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(10.00), 10000),
                new OperationDTO("sell", BigDecimal.valueOf(2.00), 5000),
                new OperationDTO("sell", BigDecimal.valueOf(20.00), 2000),
                new OperationDTO("sell", BigDecimal.valueOf(20.00), 2000),
                new OperationDTO("sell", BigDecimal.valueOf(25.00), 1000),
                new OperationDTO("buy", BigDecimal.valueOf(20.00), 10000),
                new OperationDTO("sell", BigDecimal.valueOf(15.00), 5000),
                new OperationDTO("sell", BigDecimal.valueOf(30.00), 4350),
                new OperationDTO("sell", BigDecimal.valueOf(30.00), 650)
        );

        List<Tax> taxes = processor.tax(operations);
        assertEquals(9, taxes.size());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(0).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(1).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(2).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(3).tax());
        assertEquals(BigDecimal.valueOf(3000.00).setScale(2, RoundingMode.HALF_UP), taxes.get(4).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(5).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(6).tax());
        assertEquals(BigDecimal.valueOf(3700.00).setScale(2, RoundingMode.HALF_UP), taxes.get(7).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(8).tax());
    }

    @Test
    void shouldTestCase8() {
        List<OperationDTO> operations = List.of(
                new OperationDTO("buy", BigDecimal.valueOf(10.00), 10000),
                new OperationDTO("sell", BigDecimal.valueOf(50.00), 10000),
                new OperationDTO("buy", BigDecimal.valueOf(20.00), 10000),
                new OperationDTO("sell", BigDecimal.valueOf(50.00), 10000)
        );

        List<Tax> taxes = processor.tax(operations);
        assertEquals(4, taxes.size());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(0).tax());
        assertEquals(BigDecimal.valueOf(80000.00).setScale(2, RoundingMode.HALF_UP), taxes.get(1).tax());
        assertEquals(BigDecimal.valueOf(0.00).setScale(2, RoundingMode.HALF_UP), taxes.get(2).tax());
        assertEquals(BigDecimal.valueOf(60000.00).setScale(2, RoundingMode.HALF_UP), taxes.get(3).tax());
    }
}
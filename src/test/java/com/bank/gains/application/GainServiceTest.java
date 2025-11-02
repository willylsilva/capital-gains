package com.bank.gains.application;

import com.bank.gains.application.dto.OperationDTO;
import com.bank.gains.application.dto.TaxDTO;
import com.bank.gains.application.port.out.TaxOutputPort;
import com.bank.gains.domain.Processor;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class GainServiceTest {

    @Test
    void shouldCalculateTaxesAndSendToOutputPort() {
        // Arrange
        var processor = new Processor();
        var outputPort = mock(TaxOutputPort.class);
        var service = new GainService(processor, outputPort);

        List<OperationDTO> input = List.of(
                new OperationDTO("buy", new BigDecimal("10.00"), 10000),
                new OperationDTO("sell", new BigDecimal("20.00"), 5000)
        );

        // Act
        service.calculate(input);

        // Assert (capture the value sent to outputPort)
        ArgumentCaptor<List<TaxDTO>> captor = ArgumentCaptor.forClass(List.class);
        verify(outputPort, times(1)).send(captor.capture());

        var result = captor.getValue();

        assertEquals(2, result.size());
        assertEquals(new BigDecimal("0.00"), result.get(0).tax());
        assertEquals(new BigDecimal("10000.00"), result.get(1).tax());
    }

    @Test
    void shouldHandleCaseWithNoTaxAndLossCarryForward() {
        var processor = new Processor();
        var outputPort = mock(TaxOutputPort.class);
        var service = new GainService(processor, outputPort);

        List<OperationDTO> input = List.of(
                new OperationDTO("buy", new BigDecimal("10.00"), 10000),
                new OperationDTO("sell", new BigDecimal("5.00"), 5000),
                new OperationDTO("sell", new BigDecimal("20.00"), 3000)
        );

        service.calculate(input);

        ArgumentCaptor<List<TaxDTO>> captor = ArgumentCaptor.forClass(List.class);
        verify(outputPort).send(captor.capture());
        var result = captor.getValue();

        assertEquals(List.of(
                new TaxDTO(new BigDecimal("0.00")),
                new TaxDTO(new BigDecimal("0.00")),
                new TaxDTO(new BigDecimal("1000.00"))
        ), result);
    }

    @Test
    void shouldSendEmptyTaxIfNoOperations() {
        var processor = new Processor();
        var outputPort = mock(TaxOutputPort.class);
        var service = new GainService(processor, outputPort);

        service.calculate(List.of());

        verify(outputPort).send(List.of()); // called with empty list
    }
}
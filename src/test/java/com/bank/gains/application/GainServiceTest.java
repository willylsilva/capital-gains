package com.bank.gains.application;

import com.bank.gains.application.port.out.TaxOutputPort;
import com.bank.gains.domain.Operation;
import com.bank.gains.domain.Processor;
import com.bank.gains.domain.Tax;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

class GainServiceTest {

    @Test
    void shouldReceiveAnList() {
        TaxOutputPort outputPort = mock(TaxOutputPort.class);
        Processor processor = mock(Processor.class);
        GainService service = new GainService(processor, outputPort);

        var tax = new Tax(BigDecimal.ZERO);
        List<Operation> operations = List.of(new Operation("buy", BigDecimal.valueOf(10.00), 100));

        doNothing().when(outputPort).send(anyList());
        when(processor.calculate(operations)).thenReturn(List.of(tax));

        service.calculate(Collections.emptyList());

        verify(processor, times(1)).calculate(anyList());
        verify(outputPort, times(1)).send(anyList());
    }
}
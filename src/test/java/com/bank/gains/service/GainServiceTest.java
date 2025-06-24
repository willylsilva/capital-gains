package com.bank.gains.service;

import com.bank.gains.domain.Processor;
import com.bank.gains.domain.Tax;
import com.bank.gains.service.dto.OperationDTO;
import com.bank.gains.service.port.out.TaxOutputPort;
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
        GainService service = new GainService(outputPort, processor);

        var tax = new Tax(BigDecimal.ZERO, "");
        List<OperationDTO> operations = List.of(new OperationDTO("buy", BigDecimal.valueOf(10.00), 100));

        doNothing().when(outputPort).send(anyList());
        when(processor.tax(operations)).thenReturn(List.of(tax));

        service.calculate(Collections.emptyList());

        verify(processor, times(1)).tax(anyList());
        verify(outputPort, times(1)).send(anyList());
    }
}
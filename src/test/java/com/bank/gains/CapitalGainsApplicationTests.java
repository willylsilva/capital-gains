package com.bank.gains;

import com.bank.gains.application.GainService;
import com.bank.gains.application.dto.OperationDTO;
import com.bank.gains.application.port.in.GainUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

class CapitalGainsApplicationTests {

    GainUseCase gainUseCase;
    BufferedReader reader;

    @BeforeEach
    void setup() {
        gainUseCase = mock(GainService.class);
    }

    @Test
    void shouldReceiveAnInputWithLineBreaks() throws IOException {
        var consoleInput = """
                [{"operation":"buy", "unit-cost":10.00, "quantity": 100},
                {"operation":"sell", "unit-cost":15.00, "quantity": 50},
                {"operation":"sell", "unit-cost":15.00, "quantity": 50}]
                """;

        reader = new BufferedReader(new StringReader(consoleInput));

        doNothing().when(gainUseCase).calculate(anyList());

        var app = new CapitalGainsApplication(reader, gainUseCase);
        app.run();

        verify(gainUseCase, times(1)).calculate(anyList());
    }

    @Test
    void shouldReceiveAnInputInOneLineWithTwoLists() throws IOException {
        var consoleInput = """
                [{"operation":"buy", "unit-cost":10.00, "quantity": 100},{"operation":"sell", "unit-cost":15.00, "quantity": 50},{"operation":"sell", "unit-cost":15.00, "quantity": 50}][{"operation":"buy", "unit-cost":10.00, "quantity": 10000},{"operation":"sell", "unit-cost":20.00, "quantity": 5000},{"operation":"sell", "unit-cost":5.00, "quantity": 5000}]
                """;

        reader = new BufferedReader(new StringReader(consoleInput));

        doNothing().when(gainUseCase).calculate(anyList());

        var app = new CapitalGainsApplication(reader, gainUseCase);
        app.run();

        verify(gainUseCase, times(2)).calculate(anyList());
    }

    @Test
    void shouldReceiveAnInputInputWithLineBreaksAndTwoLists() throws IOException {
        var consoleInput = """
                	[{"operation":"buy", "unit-cost":10.00, "quantity": 100},
                	{"operation":"sell", "unit-cost":15.00, "quantity": 50},
                	{"operation":"sell", "unit-cost":15.00, "quantity": 50}]
                	[{"operation":"buy", "unit-cost":10.00, "quantity": 10000},
                	{"operation":"sell", "unit-cost":20.00, "quantity": 5000},
                	{"operation":"sell", "unit-cost":5.00, "quantity": 5000}]
                """;

        reader = new BufferedReader(new StringReader(consoleInput));

        doNothing().when(gainUseCase).calculate(anyList());

        var app = new CapitalGainsApplication(reader, gainUseCase);
        app.run();

        verify(gainUseCase, times(2)).calculate(anyList());
    }

    @Test
    void shouldParseValidJsonAndDelegateToUseCase() throws IOException {
        var json = """
                    [{"operation":"buy","unit-cost":10.00,"quantity":100},
                     {"operation":"sell","unit-cost":15.00,"quantity":50}]
                """;

        var reader = new BufferedReader(new StringReader(json));
        var captor = ArgumentCaptor.forClass(List.class);

        doNothing().when(gainUseCase).calculate(captor.capture());

        var app = new CapitalGainsApplication(reader, gainUseCase);
        app.run();

        verify(gainUseCase, times(1)).calculate(anyList());

        var operations = captor.getValue();
        assertEquals(2, operations.size());
        var op1 = (OperationDTO) operations.getFirst();
        assertEquals("buy", op1.operation());
        assertEquals(new BigDecimal("10.00"), op1.unitCost());
        assertEquals(100, op1.quantity());
    }
}

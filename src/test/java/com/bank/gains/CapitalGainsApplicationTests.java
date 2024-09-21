package com.bank.gains;

import com.bank.gains.service.GainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

class CapitalGainsApplicationTests {

    GainService service;
    BufferedReader reader;

    @BeforeEach
    void setup() {
        service = mock(GainService.class);
    }

    @Test
    void shouldReceiveAnInputWithLineBreaks() throws IOException {
        var consoleInput = """
                [{"operation":"buy", "unit-cost":10.00, "quantity": 100},
                {"operation":"sell", "unit-cost":15.00, "quantity": 50},
                {"operation":"sell", "unit-cost":15.00, "quantity": 50}]
                """;

        reader = new BufferedReader(new StringReader(consoleInput));

        doNothing().when(service).calculate(anyList());

        var app = new CapitalGainsApplication(reader, service);
        app.run();

        verify(service, times(1)).calculate(anyList());
    }

    @Test
    void shouldReceiveAnInputInOneLineWithTwoLists() throws IOException {
        var consoleInput = """
                [{"operation":"buy", "unit-cost":10.00, "quantity": 100},{"operation":"sell", "unit-cost":15.00, "quantity": 50},{"operation":"sell", "unit-cost":15.00, "quantity": 50}][{"operation":"buy", "unit-cost":10.00, "quantity": 10000},{"operation":"sell", "unit-cost":20.00, "quantity": 5000},{"operation":"sell", "unit-cost":5.00, "quantity": 5000}]
                """;

        reader = new BufferedReader(new StringReader(consoleInput));

        doNothing().when(service).calculate(anyList());

        var app = new CapitalGainsApplication(reader, service);
        app.run();

        verify(service, times(2)).calculate(anyList());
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

        doNothing().when(service).calculate(anyList());

        var app = new CapitalGainsApplication(reader, service);
        app.run();

        verify(service, times(2)).calculate(anyList());
    }
}

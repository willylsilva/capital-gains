package com.bank.gains.adapter.out;

import com.bank.gains.application.dto.TaxDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StdoutOutputAdapterTest {
    private ByteArrayOutputStream outContent;
    private StdoutOutputAdapter stdoutOutput;

    @BeforeEach
    public void setUp() {
        outContent = new ByteArrayOutputStream();
        stdoutOutput = new StdoutOutputAdapter(new ObjectMapper());
        System.setOut(new PrintStream(outContent));
    }

    @Test
    public void shouldPrintAValidJsonList() {
        List<TaxDTO> taxes = List.of(new TaxDTO(BigDecimal.valueOf(10.00)));
        String jsonOutput = "[{\"tax\":10.00}]";

        stdoutOutput.send(taxes);

        assertEquals(jsonOutput + System.lineSeparator(), outContent.toString());
    }

    @Test
    public void shouldReceiveAnEmptyListAndLog() {
        List<TaxDTO> taxes = List.of();

        stdoutOutput.send(taxes);

        assertEquals("", outContent.toString());
    }

    @Test
    public void shouldReceiveANullList() {
        stdoutOutput.send(null);

        assertEquals("", outContent.toString());
    }

    @Test
    public void shouldLogErrorWhenJsonSerializationFails() throws JsonProcessingException {
        List<TaxDTO> taxes = List.of(new TaxDTO(BigDecimal.valueOf(10.00)));

        ObjectMapper mapper = Mockito.mock(ObjectMapper.class);
        StdoutOutputAdapter failedParse = new StdoutOutputAdapter(mapper);

        Mockito.when(mapper.writeValueAsString(taxes))
                .thenThrow(new JsonProcessingException("Error parsing") {
                });

        failedParse.send(taxes);
        assertTrue(outContent.toString().contains("Erro ao serializar resultado"));
    }
}
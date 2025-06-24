package com.bank.gains.adapter.out;

import com.bank.gains.service.dto.TaxDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class TaxOutputHandlerTest {

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private ObjectMapper mapper;
    private TaxOutputHandler handler;

    @BeforeEach
    public void setUp() {
        System.setOut(new PrintStream(outContent));
        mapper = spy(ObjectMapper.class);
        handler = new TaxOutputHandler(mapper);
    }

    @Test
    public void shouldPrintAValidJsonList() throws JsonProcessingException {
        List<TaxDTO> taxes = List.of(new TaxDTO(BigDecimal.valueOf(10.00), null));
        String jsonOutput = "[{\"tax\":10.00}]";
        when(mapper.writeValueAsString(taxes)).thenReturn(jsonOutput);

        handler.send(taxes);

        assertEquals(jsonOutput + System.lineSeparator(), outContent.toString());
        verify(mapper, times(1)).writeValueAsString(taxes);
    }

    @Test
    public void shouldThrownAnException() throws JsonProcessingException {
        List<TaxDTO> taxes = List.of(new TaxDTO(BigDecimal.valueOf(10.00), null));
        when(mapper.writeValueAsString(taxes)).thenThrow(new JsonProcessingException("Error") {
        });

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            handler.send(taxes);
        });

        assertEquals("Error", exception.getCause().getMessage());
        verify(mapper, times(1)).writeValueAsString(taxes);
    }

    @Test
    public void shouldReturnErrorAttribute() {
        List<TaxDTO> taxes = List.of(new TaxDTO(BigDecimal.valueOf(10.00), null), new TaxDTO(null, "Can't sell more stocks than you have"));

        String jsonOutput = "[{\"tax\":0.00},{\"error\":\"Can't sell more stocks than you have\"}]";

        handler.send(taxes);

        assertEquals(jsonOutput + System.lineSeparator(), outContent.toString());
    }

}
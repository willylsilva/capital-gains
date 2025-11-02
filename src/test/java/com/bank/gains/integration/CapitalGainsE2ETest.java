package com.bank.gains.integration;

import com.bank.gains.CapitalGainsApplication;
import com.bank.gains.adapter.out.StdoutOutputAdapter;
import com.bank.gains.application.GainService;
import com.bank.gains.application.port.in.GainUseCase;
import com.bank.gains.domain.Processor;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste E2E: entrada JSON completa → passa por todas as camadas → valida saída JSON final.
 */
public class CapitalGainsE2ETest {

    private record Out(BigDecimal tax) {
    }

    private ObjectMapper newMapper() {
        var mapper = new ObjectMapper();
        mapper.findAndRegisterModules();
        mapper.enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
        return mapper;
    }

    @Test
    void e2e_shouldCalculateTax_forSingleBlock_under20k_isExempt() throws Exception {
        // 1) simula o que seria digitado no console (STDIN)
        var input = """
                [{"operation":"buy","unit-cost":10.00,"quantity":100},
                 {"operation":"sell","unit-cost":15.00,"quantity":50}]
                """;

        // 2) prepara Reader (entrada) e captura de STDOUT (saída)
        var reader = new BufferedReader(new StringReader(input));
        var outBytes = new ByteArrayOutputStream();
        var originalOut = System.out;
        System.setOut(new PrintStream(outBytes, true, StandardCharsets.UTF_8));

        try {
            // 3) constrói os componentes REAIS (sem mocks)
            var mapper = newMapper();
            var outputAdapter = new StdoutOutputAdapter(mapper);     // injeta mapper (boa prática)
            GainUseCase useCase = new GainService(new Processor(), outputAdapter);

            // 4) roda a aplicação como no mundo real
            var app = new CapitalGainsApplication(reader, useCase);
            app.run();

            // 5) checa a saída
            var raw = outBytes.toString(StandardCharsets.UTF_8);
            // cada bloco processado costuma imprimir uma linha JSON; aqui temos 1 bloco
            var lines = raw.lines().filter(s -> !s.isBlank()).toList();
            assertEquals(1, lines.size(), "deveria haver exatamente 1 bloco de saída");

            // 6) valida o conteúdo JSON da saída do 1º bloco
            var mapperOut = newMapper();
            List<Out> result = mapperOut.readValue(lines.get(0), new TypeReference<>() {
            });
            assertEquals(2, result.size(), "deveriam vir 2 impostos (um por operação)");

            // buy -> imposto 0.00; sell <= 20k -> isento (0.00)
            assertEquals(new BigDecimal("0.00"), result.get(0).tax());
            assertEquals(new BigDecimal("0.00"), result.get(1).tax());
        } finally {
            // 7) restaura stdout SEMPRE
            System.setOut(originalOut);
        }
    }

    @Test
    void shouldExecuteCase1() throws Exception {
        // 1) simula o que seria digitado no console (STDIN)
        var input = """
                [{"operation":"buy","unit-cost":10.00,"quantity": 100},
                  {"operation":"sell","unit-cost":15.00,"quantity": 50},
                  {"operation":"sell","unit-cost":15.00,"quantity": 50}]
                """;

        // 2) prepara Reader (entrada) e captura de STDOUT (saída)
        var reader = new BufferedReader(new StringReader(input));
        var outBytes = new ByteArrayOutputStream();
        var originalOut = System.out;
        System.setOut(new PrintStream(outBytes, true, StandardCharsets.UTF_8));

        try {
            // 3) constrói os componentes REAIS (sem mocks)
            var mapper = newMapper();
            var outputAdapter = new StdoutOutputAdapter(mapper);     // injeta mapper (boa prática)
            GainUseCase useCase = new GainService(new Processor(), outputAdapter);

            // 4) roda a aplicação como no mundo real
            var app = new CapitalGainsApplication(reader, useCase);
            app.run();

            // 5) checa a saída
            var raw = outBytes.toString(StandardCharsets.UTF_8);
            // cada bloco processado costuma imprimir uma linha JSON; aqui temos 1 bloco
            var lines = raw.lines().filter(s -> !s.isBlank()).toList();
            assertEquals(1, lines.size(), "deveria haver exatamente 1 bloco de saída");

            // 6) valida o conteúdo JSON da saída do 1º bloco
            var mapperOut = newMapper();
            List<Out> result = mapperOut.readValue(lines.get(0), new TypeReference<>() {
            });
            assertEquals(3, result.size(), "deveriam vir 3 impostos (um por operação)");

            // buy -> imposto 0.00; sell <= 20k -> isento (0.00)
            assertEquals(new BigDecimal("0.00"), result.get(0).tax());
            assertEquals(new BigDecimal("0.00"), result.get(1).tax());
            assertEquals(new BigDecimal("0.00"), result.get(2).tax());
        } finally {
            // 7) restaura stdout SEMPRE
            System.setOut(originalOut);
        }
    }

    /**
     * Multibloco: duas listas JSON em sequência → app deve processar e imprimir 2 linhas de saída.
     */
    @Test
    void e2e_shouldProcessTwoJsonBlocks_printTwoOutputLines() throws Exception {
        var input = """
                [{"operation":"buy","unit-cost":10.00,"quantity":100},
                 {"operation":"sell","unit-cost":15.00,"quantity":50}]
                [{"operation":"buy","unit-cost":20.00,"quantity":10}]
                """;

        var reader = new BufferedReader(new StringReader(input));
        var outBytes = new ByteArrayOutputStream();
        var originalOut = System.out;
        System.setOut(new PrintStream(outBytes, true, StandardCharsets.UTF_8));

        try {
            var mapper = newMapper();
            var outputAdapter = new StdoutOutputAdapter(mapper);
            var useCase = new GainService(new Processor(), outputAdapter);

            var app = new CapitalGainsApplication(reader, useCase);
            app.run();

            var raw = outBytes.toString(StandardCharsets.UTF_8);
            var lines = raw.lines().filter(s -> !s.isBlank()).toList();
            assertEquals(2, lines.size(), "deveriam existir 2 linhas de saída (2 blocos)");

            // valida minimamente o primeiro bloco
            var result1 = newMapper().readValue(lines.get(0), new TypeReference<List<Out>>() {
            });
            assertFalse(result1.isEmpty());
            assertEquals(new BigDecimal("0.00"), result1.get(0).tax());

            // valida minimamente o segundo bloco
            var result2 = newMapper().readValue(lines.get(1), new TypeReference<List<Out>>() {
            });
            assertEquals(1, result2.size());
            assertEquals(new BigDecimal("0.00"), result2.get(0).tax()); // buy → sempre 0.00
        } finally {
            System.setOut(originalOut);
        }
    }

    /**
     * Robustez: entrada inválida não deve derrubar o processo.
     * Se seu app imprime uma mensagem de erro, você pode checar sua presença na saída.
     */
    @Test
    void e2e_shouldNotCrash_onInvalidJson() {
        var invalid = """
                [{"operation":"buy","unit-cost":10.00,"quantity":100},
                 {"operation":"sell"  // faltando campos e colchetes
                """;

        var reader = new BufferedReader(new StringReader(invalid));
        var outBytes = new ByteArrayOutputStream();
        var originalOut = System.out;
        System.setOut(new PrintStream(outBytes, true, StandardCharsets.UTF_8));

        try {
            var mapper = newMapper();
            var outputAdapter = new StdoutOutputAdapter(mapper);
            var useCase = new GainService(new Processor(), outputAdapter);

            var app = new CapitalGainsApplication(reader, useCase);

            // o app deve lidar com o erro internamente (não explodir)
            assertDoesNotThrow(app::run);

            // opcional: verificar que ao menos alguma mensagem apareceu ou que nada foi impresso
            // var raw = outBytes.toString(StandardCharsets.UTF_8);
            // assertTrue(raw.isEmpty() || raw.contains("Erro"));
        } finally {
            System.setOut(originalOut);
        }
    }
}
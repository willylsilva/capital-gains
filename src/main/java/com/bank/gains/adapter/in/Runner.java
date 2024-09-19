package com.bank.gains.adapter.in;

import com.bank.gains.adapter.dto.Operation;
import com.bank.gains.service.dto.OperationDTO;
import com.bank.gains.service.port.in.TaxInputPort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.List;

@Component
public class Runner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(Runner.class);
    private final ObjectMapper mapper;
    private final TaxInputPort tax;

    public Runner(ObjectMapper mapper, TaxInputPort tax) {
        this.mapper = mapper;
        this.tax = tax;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("start");

        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String inputLine;

        System.out.println("Digite o JSON ou uma linha em branco para sair:");

        while ((inputLine = reader.readLine()) != null && !inputLine.trim().isEmpty()) {
            try {
                String[] jsonLists = inputLine.split("]");
                for (String json : jsonLists) {

                    json = json + "]";
//                    if (!json.startsWith("[")) {
//                        json = "[" + json;
//                    }

                    List<Operation> operations = parseOperations(json);

                    tax.calculate(toDTO(operations));

                    operations.clear();
                }

            } catch (Exception e) {
                System.out.println("Erro ao processar JSON: " + e.getMessage());
            }
        }
        System.out.println("Leitura finalizada.");
    }

    private List<Operation> parseOperations(String json) throws JsonProcessingException {
        return mapper.readValue(json, new TypeReference<>() {
        });
    }

    private List<OperationDTO> toDTO(List<Operation> operation) {
        return operation.stream().map(it -> new OperationDTO(
                it.operation(),
                BigDecimal.valueOf(it.unitCost()),
                it.quantity()
        )).toList();
    }
}

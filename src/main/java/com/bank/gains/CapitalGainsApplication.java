package com.bank.gains;

import com.bank.gains.adapter.out.StdoutOutputAdapter;
import com.bank.gains.application.GainService;
import com.bank.gains.application.dto.OperationDTO;
import com.bank.gains.application.port.in.GainUseCase;
import com.bank.gains.domain.Processor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

public class CapitalGainsApplication {

    private final GainUseCase gainUseCase;
    private final BufferedReader reader;

    public CapitalGainsApplication(BufferedReader reader, GainUseCase gainUseCase) {
        this.reader = reader;
        this.gainUseCase = gainUseCase;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        GainUseCase gainUseCase = new GainService(new Processor(), new StdoutOutputAdapter(new ObjectMapper()));
        CapitalGainsApplication application = new CapitalGainsApplication(reader, gainUseCase);
        application.run();
    }

    public void run() throws IOException {
        String inputLine;
        StringBuilder jsonBuilder = new StringBuilder();

        while ((inputLine = reader.readLine()) != null && !inputLine.trim().isEmpty()) {
            jsonBuilder.append(inputLine.trim());

            if (jsonBuilder.toString().endsWith("]")) {
                processJson(jsonBuilder.toString());
                jsonBuilder.setLength(0);
            }
        }
    }

    private void processJson(String json) {
        try {
            String[] jsonLists = json.split("](?=\\[)");
            for (String jsonList : jsonLists) {
                jsonList = jsonList + "]";
                gainUseCase.calculate(parseOperations(jsonList));
            }
        } catch (Exception e) {
            System.out.println("Erro ao processar JSON: " + e.getMessage());
        }
    }

    private List<OperationDTO> parseOperations(String json) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        //TypeReference para ajudar a garantir correta desserialização
        return mapper.readValue(json, new TypeReference<>() {
        });
    }
}
package com.bank.gains;

import com.bank.gains.adapter.dto.Operation;
import com.bank.gains.adapter.out.TaxOutputHandler;
import com.bank.gains.domain.Processor;
import com.bank.gains.service.GainService;
import com.bank.gains.service.dto.OperationDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.List;

public class CapitalGainsApplication {

	private final GainService service;
	private final BufferedReader reader;

	public CapitalGainsApplication(BufferedReader reader, GainService service) {
		this.reader = reader;
		this.service = service;
	}

	public static void main(String[] args) throws IOException {
		BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
		GainService service = new GainService(new TaxOutputHandler(new ObjectMapper()), new Processor());
		CapitalGainsApplication application = new CapitalGainsApplication(reader, service);
		application.run();
	}

	void run() throws IOException {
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
				List<Operation> operations = parseOperations(jsonList);
				service.calculate(toDTO(operations));
			}
		} catch (Exception e) {
			System.out.println("Erro ao processar JSON: " + e.getMessage());
		}
	}

	private List<Operation> parseOperations(String json) throws JsonProcessingException {
		ObjectMapper mapper = new ObjectMapper();
		//TypeReference para ajudar a garantir correta desserialização
		return mapper.readValue(json, new TypeReference<>() {});
	}

	private List<OperationDTO> toDTO(List<Operation> operation) {
		return operation.stream().map(it -> new OperationDTO(
				it.operation(),
				BigDecimal.valueOf(it.unitCost()),
				it.quantity()
		)).toList();
	}
}
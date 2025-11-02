package com.bank.gains.adapter.out;

import com.bank.gains.application.dto.TaxDTO;
import com.bank.gains.application.port.out.TaxOutputPort;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

public class StdoutOutputAdapter implements TaxOutputPort {

    private final ObjectMapper mapper;

    public StdoutOutputAdapter(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public void send(List<TaxDTO> operationTaxes) {
        if (operationTaxes == null || operationTaxes.isEmpty()) {
            return;
        }

        try {
            System.out.println(mapper.writeValueAsString(operationTaxes));
        } catch (Exception e) {
            System.out.println("Erro ao serializar resultado: " + e.getMessage());
        }
    }
}

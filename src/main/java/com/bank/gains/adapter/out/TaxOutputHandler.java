package com.bank.gains.adapter.out;

import com.bank.gains.service.dto.TaxDTO;
import com.bank.gains.service.port.out.TaxOutputPort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

public class TaxOutputHandler implements TaxOutputPort {
    private final ObjectMapper mapper;

    public TaxOutputHandler(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void send(List<TaxDTO> taxes) {

        try {
            System.out.println(mapper.writeValueAsString(taxes));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}

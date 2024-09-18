package com.bank.gains.adapter.out;

import com.bank.gains.service.dto.TaxDTO;
import com.bank.gains.service.port.in.TaxOutputPort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TaxOutputHandler implements TaxOutputPort {
    private static final Logger log = LoggerFactory.getLogger(TaxOutputHandler.class);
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

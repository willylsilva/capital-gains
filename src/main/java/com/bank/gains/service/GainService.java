package com.bank.gains.service;

import com.bank.gains.domain.Processor;
import com.bank.gains.service.dto.OperationDTO;
import com.bank.gains.service.dto.TaxDTO;
import com.bank.gains.service.port.out.TaxOutputPort;

import java.util.List;

public class GainService {
    private final TaxOutputPort outputHandler;
    private final Processor processor;

    public GainService(TaxOutputPort outputHandler, Processor processor) {
        this.outputHandler = outputHandler;
        this.processor = processor;
    }

    public void calculate(List<OperationDTO> dto) {
        var taxes = processor.tax(dto);
        outputHandler.send(taxes.stream().map(it -> new TaxDTO(it.tax(), it.error())).toList());
    }
}

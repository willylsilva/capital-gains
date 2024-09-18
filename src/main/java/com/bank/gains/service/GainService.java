package com.bank.gains.service;

import com.bank.gains.domain.Processor;
import com.bank.gains.service.dto.OperationDTO;
import com.bank.gains.service.dto.TaxDTO;
import com.bank.gains.service.port.in.TaxInputPort;
import com.bank.gains.service.port.in.TaxOutputPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GainService implements TaxInputPort {

    private final TaxOutputPort outputHandler;

    public GainService(TaxOutputPort outputHandler) {
        this.outputHandler = outputHandler;
    }

    @Override
    public void calculate(List<OperationDTO> dto) {

        var process = new Processor();

        var taxes = process.tax(dto);

        outputHandler.send(taxes.stream().map(it -> new TaxDTO(it.tax())).toList());
    }
}

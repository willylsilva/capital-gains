package com.bank.gains.application;

import com.bank.gains.application.dto.OperationDTO;
import com.bank.gains.application.dto.TaxDTO;
import com.bank.gains.application.port.in.GainUseCase;
import com.bank.gains.application.port.out.TaxOutputPort;
import com.bank.gains.domain.Operation;
import com.bank.gains.domain.Processor;
import com.bank.gains.domain.Tax;

import java.math.RoundingMode;
import java.util.List;

public class GainService implements GainUseCase {
    private final Processor processor;
    private final TaxOutputPort outputPort;

    public GainService(Processor processor, TaxOutputPort outputPort) {
        this.processor = processor;
        this.outputPort = outputPort;
    }

    public void calculate(List<OperationDTO> operations) {
        var taxes = processor.calculate(
                operations
                        .stream()
                        .map(this::operationToDomain)
                        .toList()
        );

        outputPort.send(taxes
                .stream()
                .map(this::taxToDto)
                .toList()
        );
    }

    private Operation operationToDomain(OperationDTO dto) {
        return new Operation(
                dto.operation(),
                dto.unitCost(),
                dto.quantity()
        );
    }

    private TaxDTO taxToDto(Tax domain) {
        return new TaxDTO(domain.tax().setScale(2, RoundingMode.HALF_UP));
    }
}

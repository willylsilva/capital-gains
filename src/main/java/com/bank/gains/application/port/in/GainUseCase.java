package com.bank.gains.application.port.in;

import com.bank.gains.application.dto.OperationDTO;

import java.util.List;

public interface GainUseCase {
    void calculate(List<OperationDTO> operations);
}

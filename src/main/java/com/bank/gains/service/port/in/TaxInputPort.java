package com.bank.gains.service.port.in;

import com.bank.gains.service.dto.OperationDTO;
import com.bank.gains.service.dto.TaxDTO;

import java.util.List;

public interface TaxInputPort {
    void calculate(List<OperationDTO> dto);
}

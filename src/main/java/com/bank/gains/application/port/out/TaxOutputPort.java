package com.bank.gains.application.port.out;

import com.bank.gains.application.dto.TaxDTO;

import java.util.List;

public interface TaxOutputPort {
    void send(List<TaxDTO> operationTaxes);
}

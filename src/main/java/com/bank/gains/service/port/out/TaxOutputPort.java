package com.bank.gains.service.port.out;

import com.bank.gains.service.dto.TaxDTO;

import java.util.List;

public interface TaxOutputPort {

    void send(List<TaxDTO> taxes);
}

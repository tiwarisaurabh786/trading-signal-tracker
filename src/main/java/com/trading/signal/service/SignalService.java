package com.trading.signal.service;

import java.util.List;

import com.trading.signal.dto.CreateSignalRequest;
import com.trading.signal.entity.Signal;

public interface SignalService {

    Signal createSignal(CreateSignalRequest request);

    List<Signal> getAllSignals();

    Signal getSignalById(Long id);

    void deleteSignal(Long id);

    Signal evaluateSignal(Long id);
}
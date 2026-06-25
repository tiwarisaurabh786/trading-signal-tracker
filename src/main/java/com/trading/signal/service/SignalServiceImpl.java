package com.trading.signal.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.trading.signal.dto.BinancePriceResponse;
import com.trading.signal.dto.CreateSignalRequest;
import com.trading.signal.entity.Direction;
import com.trading.signal.entity.Signal;
import com.trading.signal.entity.SignalStatus;
import com.trading.signal.exception.BadRequestException;
import com.trading.signal.exception.ResourceNotFoundException;
import com.trading.signal.repository.SignalRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SignalServiceImpl implements SignalService {

    private final SignalRepository signalRepository;
    private final RestTemplate restTemplate;

    @Override
    public Signal createSignal(CreateSignalRequest request) {

        validateSignal(request);

        Signal signal = Signal.builder()
                .symbol(request.getSymbol().toUpperCase())
                .direction(request.getDirection())
                .entryPrice(request.getEntryPrice())
                .stopLoss(request.getStopLoss())
                .targetPrice(request.getTargetPrice())
                .entryTime(request.getEntryTime())
                .expiryTime(request.getExpiryTime())
                .status(SignalStatus.OPEN)
                .build();

        return signalRepository.save(signal);
    }

    @Override
    public List<Signal> getAllSignals() {
        return signalRepository.findAll();
    }

    @Override
    public Signal getSignalById(Long id) {
        return signalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Signal not found with id: " + id));
    }

    @Override
    public void deleteSignal(Long id) {
        Signal signal = getSignalById(id);
        signalRepository.delete(signal);
    }

    @Override
    public Signal evaluateSignal(Long id) {

        Signal signal = getSignalById(id);

        if (signal.getStatus() != SignalStatus.OPEN) {
            return signal;
        }

        double currentPrice = fetchLivePrice(signal.getSymbol());

        evaluateSignalStatus(signal, currentPrice);

        signal.setRealizedRoi(calculateROI(signal, currentPrice));

        return signalRepository.save(signal);
    }

    private double fetchLivePrice(String symbol) {
        String url = "https://api.binance.com/api/v3/ticker/price?symbol=" + symbol;

        BinancePriceResponse response =
                restTemplate.getForObject(url, BinancePriceResponse.class);

        if (response == null || response.getPrice() == null) {
            throw new RuntimeException("Unable to fetch live price from Binance");
        }

        return Double.parseDouble(response.getPrice());
    }

    private void evaluateSignalStatus(Signal signal, double currentPrice) {

        if (signal.getStatus() != SignalStatus.OPEN) {
            return;
        }

        if (signal.getDirection() == Direction.BUY) {

            if (currentPrice >= signal.getTargetPrice()) {
                signal.setStatus(SignalStatus.TARGET_HIT);
                return;
            }

            if (currentPrice <= signal.getStopLoss()) {
                signal.setStatus(SignalStatus.STOPLOSS_HIT);
                return;
            }
        }

        if (signal.getDirection() == Direction.SELL) {

            if (currentPrice <= signal.getTargetPrice()) {
                signal.setStatus(SignalStatus.TARGET_HIT);
                return;
            }

            if (currentPrice >= signal.getStopLoss()) {
                signal.setStatus(SignalStatus.STOPLOSS_HIT);
                return;
            }
        }

        if (LocalDateTime.now().isAfter(signal.getExpiryTime())) {
            signal.setStatus(SignalStatus.EXPIRED);
        }
    }

    private double calculateROI(Signal signal, double currentPrice) {

        double roi;

        if (signal.getDirection() == Direction.BUY) {
            roi = ((currentPrice - signal.getEntryPrice()) / signal.getEntryPrice()) * 100;
        } else {
            roi = ((signal.getEntryPrice() - currentPrice) / signal.getEntryPrice()) * 100;
        }

        return Math.round(roi * 100.0) / 100.0;
    }

    private void validateSignal(CreateSignalRequest request) {

        if (request.getExpiryTime().isBefore(request.getEntryTime())) {
            throw new BadRequestException("Expiry time must be after entry time");
        }

        if (request.getEntryTime().isBefore(LocalDateTime.now().minusHours(24))) {
            throw new BadRequestException("Entry time cannot be older than 24 hours");
        }

        if (request.getDirection() == Direction.BUY) {

            if (request.getStopLoss() >= request.getEntryPrice()) {
                throw new BadRequestException("For BUY signal stoploss must be less than entry price");
            }

            if (request.getTargetPrice() <= request.getEntryPrice()) {
                throw new BadRequestException("For BUY signal target price must be greater than entry price");
            }
        }

        if (request.getDirection() == Direction.SELL) {

            if (request.getStopLoss() <= request.getEntryPrice()) {
                throw new BadRequestException("For SELL signal stoploss must be greater than entry price");
            }

            if (request.getTargetPrice() >= request.getEntryPrice()) {
                throw new BadRequestException("For SELL signal target price must be less than entry price");
            }
        }
    }
}
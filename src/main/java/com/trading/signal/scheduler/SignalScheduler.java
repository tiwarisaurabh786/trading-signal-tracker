package com.trading.signal.scheduler;

import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.trading.signal.entity.Signal;
import com.trading.signal.entity.SignalStatus;
import com.trading.signal.repository.SignalRepository;
import com.trading.signal.service.SignalService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SignalScheduler {

    private final SignalRepository signalRepository;
    private final SignalService signalService;

    @Scheduled(fixedRate = 60000)
    // 1 minutes of case senario
    public void monitorSignals() {

     List<Signal> openSignals = signalRepository.findByStatus(SignalStatus.OPEN);

       for (Signal signal : openSignals) {
            if (signal.getStatus() == SignalStatus.OPEN) {
                signalService.evaluateSignal(signal.getId());
            }
        }

        System.out.println("Scheduler executed successfully.");
    }
}
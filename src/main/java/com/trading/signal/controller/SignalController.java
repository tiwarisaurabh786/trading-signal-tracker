package com.trading.signal.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.trading.signal.dto.ApiResponse;
import com.trading.signal.dto.CreateSignalRequest;
import com.trading.signal.entity.Signal;
import com.trading.signal.service.SignalService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/signals")
@RequiredArgsConstructor
public class SignalController {

    private final SignalService signalService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Signal> createSignal(
            @Valid @RequestBody CreateSignalRequest request) {

        Signal signal = signalService.createSignal(request);

        return ApiResponse.<Signal>builder()
                .success(true)
                .message("Signal created successfully")
                .data(signal)
                .build();
    }

    @GetMapping
    public ApiResponse<List<Signal>> getAllSignals() {

        return ApiResponse.<List<Signal>>builder()
                .success(true)
                .message("Signals fetched successfully")
                .data(signalService.getAllSignals())
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<Signal> getSignalById(@PathVariable Long id) {

        return ApiResponse.<Signal>builder()
                .success(true)
                .message("Signal fetched successfully")
                .data(signalService.getSignalById(id))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteSignal(@PathVariable Long id) {

        signalService.deleteSignal(id);

        return ApiResponse.<String>builder()
                .success(true)
                .message("Signal deleted successfully")
                .data("Deleted")
                .build();
    }

    @GetMapping("/{id}/status")
    public ApiResponse<Signal> evaluateSignal(@PathVariable Long id) {

        Signal signal = signalService.evaluateSignal(id);

        return ApiResponse.<Signal>builder()
                .success(true)
                .message("Signal evaluated successfully")
                .data(signal)
                .build();
    }
}
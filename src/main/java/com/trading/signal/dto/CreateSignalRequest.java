package com.trading.signal.dto;

import java.time.LocalDateTime;

import com.trading.signal.entity.Direction;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateSignalRequest {

    @NotBlank(message = "Symbol is required")
    private String symbol;

    @NotNull(message = "Direction is required")
    private Direction direction;

    @NotNull(message = "Entry price is required")
    private Double entryPrice;

    @NotNull(message = "Stoploss is required")
    private Double stopLoss;

    @NotNull(message = "Target price is required")
    private Double targetPrice;

    @NotNull(message = "Entry time required")
    private LocalDateTime entryTime;

    @NotNull(message = "Expiry time required")
    private LocalDateTime expiryTime;
}
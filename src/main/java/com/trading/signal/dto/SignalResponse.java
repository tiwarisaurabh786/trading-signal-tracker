package com.trading.signal.dto;

import java.time.LocalDateTime;

import com.trading.signal.entity.Direction;
import com.trading.signal.entity.SignalStatus;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignalResponse {

    private Long id;
    private String symbol;
    private Direction direction;
    private Double entryPrice;
    private Double stopLoss;
    private Double targetPrice;
    private LocalDateTime entryTime;
    private LocalDateTime expiryTime;
    private SignalStatus status;
    private Double realizedRoi;
}
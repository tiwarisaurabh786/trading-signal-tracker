package com.trading.signal.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import com.trading.signal.entity.Signal;
import com.trading.signal.entity.SignalStatus;

public interface SignalRepository extends JpaRepository<Signal, Long> {
    List<Signal> findByStatus(SignalStatus  status);
}
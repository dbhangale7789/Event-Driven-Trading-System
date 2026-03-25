// Signal Event: intermediate between Strategy-Engine and PnL-Engine.

package com.trading.simulator.events;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import com.trading.simulator.strategy.StrategyType;

public record SignalEvent
(
    String symbol,
    Signal signal,
    Instant timestamp,
    String strategyName,
    double confidence,          // must be between [0.00, 1.00]
    StrategyType strategyType
) {
    // For display (Human readable)
    public String dateTime()
    {
        return FORMATTER.format(timestamp.atZone(ZoneId.systemDefault()));
    }

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
}

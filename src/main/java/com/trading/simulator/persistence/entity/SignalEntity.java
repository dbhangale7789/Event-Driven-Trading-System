// DB: signals

package com.trading.simulator.persistence.entity;

import java.time.Instant;
import java.util.UUID;

import com.trading.simulator.persistence.enums.SignalType;

public record SignalEntity(
    UUID signalId,
    UUID simulationId,
    UUID strategyId,
    String symbol,
    SignalType signalType,
    Instant createdAt
) {
    @Override
    public String toString() {
        return """
                SignalEntity {
                    signalId     = %s
                    simulationId = %s
                    strategyId   = %s
                    symbol       = %s
                    signalType   = %s
                    createdAt    = %s
                }
            """.formatted(
                signalId,
                simulationId,
                strategyId,
                symbol,
                signalType,
                createdAt
            );
    }
}

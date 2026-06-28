// DB:simulations

package com.trading.simulator.persistence.entity;

import com.trading.simulator.persistence.enums.SimulationStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SimulationEntity
(
    UUID simulationId,
    Instant startTime,
    Instant endTime,
    BigDecimal initialCapital,
    SimulationStatus simulationStatus
) {
    @Override
    public String toString() {
        return """
                SimulationEntity {
                    simulationId     = %s
                    startTime        = %s
                    endTime          = %s
                    initialCapital   = %s
                    simulationStatus = %s
                }
            """.formatted(
                simulationId,
                startTime,
                endTime,
                initialCapital,
                simulationStatus
            );
    }
}

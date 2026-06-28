// DB: positions

package com.trading.simulator.persistence.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PositionEntity(
    UUID simulationId,
    String symbol,
    int quantity,
    BigDecimal avgPrice,
    Instant updatedAt
) {
    @Override
    public String toString() {
        return """
                PositionEntity {
                    simulationId = %s
                    symbol       = %s
                    quantity     = %d
                    avgPrice     = %s
                    updatedAt    = %s
                }
            """.formatted(
                simulationId,
                symbol,
                quantity,
                avgPrice,
                updatedAt
            );
    }
}

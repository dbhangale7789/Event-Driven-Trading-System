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
}

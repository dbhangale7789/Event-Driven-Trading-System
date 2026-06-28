// DB: strategies

package com.trading.simulator.persistence.entity;

import java.util.UUID;

public record StrategyEntity(
    UUID strategyID,
    UUID simulationID,
    String strategyName
) {
}

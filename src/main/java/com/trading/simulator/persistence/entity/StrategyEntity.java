// DB: strategies

package com.trading.simulator.persistence.entity;

import java.util.UUID;

public record StrategyEntity(
    UUID strategyId,
    UUID simulationId,
    String strategyName
) {
    @Override
    public String toString() {
        return """
                StrategyEntity {
                    strategyId   = %s
                    simulationId = %s
                    strategyName = %s
                }
            """.formatted(
                    strategyId,
                    simulationId,
                    strategyName
        );
    }
}

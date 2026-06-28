// DB: strategy_symbols

package com.trading.simulator.persistence.entity;

import java.util.UUID;

public record StrategySymbolEntity(
    UUID strategyId,
    String symbol
) {
    @Override
    public String toString() {
        return """
                StrategySymbolEntity {
                    strategyId = %s
                    symbol     = %s
                }
            """.formatted(
                strategyId,
                symbol
            );
    }
}

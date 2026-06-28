// DB: symbols

package com.trading.simulator.persistence.entity;

public record SymbolEntity(
    String symbol,
    String symbolDescription,
    int tickRate
) {
    @Override
    public String toString() {
        return """
                SymbolEntity {
                    symbol            = %s
                    symbolDescription = %s
                    tickRate          = %d
                }
            """.formatted(
                symbol,
                symbolDescription,
                tickRate
            );
    }
}

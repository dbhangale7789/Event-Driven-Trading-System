// DB: symbols

package com.trading.simulator.persistence.entity;

public record SymbolEntity(
    String symbol,
    String symbolDescription,
    int tickRate
) {
    
}

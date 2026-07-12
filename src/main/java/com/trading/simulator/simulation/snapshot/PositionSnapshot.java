package com.trading.simulator.simulation.snapshot;

public record PositionSnapshot (
        String symbol,
        int quantity,
        double avgPrice,
        double realizedPnL
)
{}

package com.trading.simulator.simulation.snapshot;

public record SymbolSnapshot(
        String symbol,
        double currentPrice
)
{}

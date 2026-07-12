package com.trading.simulator.simulation.snapshot;

public record PortfolioSnapshot (
        double currentCapital,
        double totalRealizedPnL,
        double totalFeesPaid
)
{}

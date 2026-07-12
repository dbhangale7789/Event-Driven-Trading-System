package com.trading.simulator.simulation.snapshot;

import com.trading.simulator.simulation.SimulationStatus;

import java.util.List;
import java.util.UUID;

public record SimulationSnapshot(
        UUID simulationId,
        SimulationStatus status,

        PortfolioSnapshot portfolio,

        List<PositionSnapshot> positionSnapshots,

        List<SymbolSnapshot> marketSnapshot
)
{}

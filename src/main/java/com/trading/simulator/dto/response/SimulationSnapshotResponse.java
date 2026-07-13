package com.trading.simulator.dto.response;

import com.trading.simulator.simulation.SimulationStatus;
import com.trading.simulator.simulation.snapshot.PortfolioSnapshot;
import com.trading.simulator.simulation.snapshot.PositionSnapshot;
import com.trading.simulator.simulation.snapshot.SymbolSnapshot;

import java.util.List;
import java.util.UUID;

public record SimulationSnapshotResponse(
        UUID simulationId,
        SimulationStatus simulationStatus,

        PortfolioSnapshot portfolio,

        List<PositionSnapshot> positionSnapshots,

        List<SymbolSnapshot> marketSnapshot
)
{}

package com.trading.simulator.dto.response;

import com.trading.simulator.simulation.SimulationStatus;

import java.util.UUID;

public record SimulationResponse(
        UUID simulationId,
        SimulationStatus simulationStatus,
        int symbolCount,
        double initialCapital
)
{}
package com.trading.simulator.dto.response;

import java.util.UUID;

public record SimulationResponse(
        UUID simulationId,
        int symbolCount,
        double initialCapital
)
{}
package com.trading.simulator.exception;

import java.util.UUID;

public class SimulationNotFoundException extends RuntimeException
{
    public SimulationNotFoundException(UUID simulationId)
    {
        super("Simulation " + simulationId + " does not exist.");
    }
}

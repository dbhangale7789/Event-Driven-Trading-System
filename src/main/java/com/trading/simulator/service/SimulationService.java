package com.trading.simulator.service;

import com.trading.simulator.dto.request.CreateSimulationRequest;
import com.trading.simulator.dto.response.SimulationResponse;
import com.trading.simulator.exception.SimulationNotFoundException;
import com.trading.simulator.simulation.SimulationManager;
import com.trading.simulator.simulation.TradingSimulation;
import com.trading.simulator.simulation.TradingSimulationConfig;
import com.trading.simulator.simulation.config.DefaultTradingSimulationConfig;

import java.util.List;
import java.util.UUID;

public class SimulationService {
    private final SimulationManager simulationManager;

    public SimulationService(
            SimulationManager simulationManager
    ) {
        this.simulationManager = simulationManager;
    }

    private SimulationResponse toResponse(TradingSimulation simulation){
        return new SimulationResponse(
                simulation.getSimulationUUID(),
                simulation.getStatus(),
                simulation.getConfig().symbols().size(),
                simulation.getConfig().initialCapital()
        );
    }

    public SimulationResponse createSimulation(CreateSimulationRequest request) {
        TradingSimulationConfig config = DefaultTradingSimulationConfig.create();
        UUID id = simulationManager.createSimulation(config);

        TradingSimulation simulation = simulationManager.getSimulation(id);

        return toResponse(simulation);
    }

    public SimulationResponse getSimulation(UUID id) {
        TradingSimulation simulation = simulationManager.getSimulation(id);

        if (simulation == null) {
            throw new SimulationNotFoundException(id);
        }

        return toResponse(simulation);
    }

    public boolean startSimulation(UUID simulationId){
        return simulationManager.startSimulation(simulationId);
    }

    public boolean stopSimulation(UUID simulationId){
        return simulationManager.stopSimulation(simulationId);
    }

    public boolean deleteSimulation(UUID simulationId){
        return simulationManager.deleteSimulation(simulationId);
    }

    public List<SimulationResponse> getSimulations(){
        return simulationManager.getAllSimulations()
                .stream()
                .map(this::toResponse)
                .toList();
    }
}

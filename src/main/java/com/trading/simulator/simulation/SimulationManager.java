package com.trading.simulator.simulation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SimulationManager
{
    private final SimulationFactory simulationFactory;
    private final Map<UUID, TradingSimulation> tradingSimulations;

    public SimulationManager(SimulationFactory simulationFactory){
        this.simulationFactory = simulationFactory;
        this.tradingSimulations = new ConcurrentHashMap<>();
    }

    public UUID createSimulation(TradingSimulationConfig config) {
        TradingSimulation simulation = simulationFactory.create(config);
        tradingSimulations.put(
                simulation.getSimulationUUID(),
                simulation
        );
        return simulation.getSimulationUUID();
    }

    public boolean startSimulation(UUID simulationUUID) {
        TradingSimulation simulation = tradingSimulations.get(simulationUUID);

        if (simulation == null) {
            return false;
        }

        if (simulation.getStatus() == SimulationStatus.RUNNING) { return true; }

        simulation.start();
        return true;
    }

    public boolean stopSimulation(UUID simulationUUID) {
        TradingSimulation simulation = tradingSimulations.get(simulationUUID);

        if (simulation == null) {
            return false;
        }

        if (simulation.getStatus() == SimulationStatus.STOPPED) { return true; }

        simulation.stop();
        return true;
    }

    public boolean deleteSimulation(UUID simulationUUID) {
        TradingSimulation simulation = tradingSimulations.get(simulationUUID);

        if (simulation == null) {
            return false;
        }

        if (simulation.getStatus() != SimulationStatus.STOPPED){ simulation.stop(); }

        tradingSimulations.remove(simulationUUID);

        return true;
    }

    public TradingSimulation getSimulation(UUID uuid) {
        return tradingSimulations.get(uuid);
    }

    public List<TradingSimulation> getAllSimulations() {
        return new ArrayList<>(tradingSimulations.values());
    }
}

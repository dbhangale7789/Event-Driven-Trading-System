package com.trading.simulator.simulation;

import com.trading.simulator.exception.SimulationNotFoundException;
import com.trading.simulator.simulation.snapshot.SimulationSnapshot;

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

    public SimulationSnapshot getSimulationSnapshot(UUID simulationId) {
        TradingSimulation simulation = tradingSimulations.get(simulationId);

        if (simulation == null) {
            throw new SimulationNotFoundException(simulationId);
        }
        return simulation.getSnapshot();
    }

    public TradingSimulation getSimulation(UUID simulationId) {
        TradingSimulation simulation = tradingSimulations.get(simulationId);

        if (simulation == null) {
            throw new SimulationNotFoundException(simulationId);
        }

        return simulation;
    }

    public List<TradingSimulation> getAllSimulations() {
        return new ArrayList<>(tradingSimulations.values());
    }
}

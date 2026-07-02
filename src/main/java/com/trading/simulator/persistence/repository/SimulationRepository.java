// Simulation Repositary interface

package com.trading.simulator.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.entity.SimulationEntity;

public interface SimulationRepository
{
    void save (SimulationEntity simulationEntity);

    Optional<SimulationEntity> findById(UUID simulationId);

    List<SimulationEntity> findAll();

    void update(SimulationEntity simulationEntity);

    boolean delete(UUID simulationId);
}

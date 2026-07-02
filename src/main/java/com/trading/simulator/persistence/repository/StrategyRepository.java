// Strategy Repository interface

package com.trading.simulator.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.entity.StrategyEntity;

public interface StrategyRepository
{
    void save (StrategyEntity strategyEntity);

    Optional<StrategyEntity> findById(UUID strategyId);

    List<StrategyEntity> findBySimulationId(UUID simulationId);

    void update(StrategyEntity strategyEntity);

    boolean delete(UUID StrategyId);
}

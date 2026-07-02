// Signal Repository interface

package com.trading.simulator.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.entity.SignalEntity;

public interface SignalRepository
{
    void save(SignalEntity signalEntity);

    Optional<SignalEntity> findById(UUID signalId);

    List<SignalEntity> findBySimulationId(UUID simulationId);

    List<SignalEntity> findByStrategyId(UUID strategyId);

    List<SignalEntity> findBySymbol(
        UUID simulationId,
        String symbol
    );
}

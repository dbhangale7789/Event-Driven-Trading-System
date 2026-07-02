// Strategy Symbol repository interface

package com.trading.simulator.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.entity.StrategySymbolEntity;

public interface StrategySymbolRepository
{
    void save(StrategySymbolEntity strategySymbolEntity);

    List<StrategySymbolEntity> findByStrategyId(UUID strategyId);

    Optional<StrategySymbolEntity> findById(
        UUID strategyId,
        String symbol
    );

    boolean delete(
        UUID strategyId,
        String symbol
    );

    boolean deleteAllByStrategyId(UUID strategyId);
}

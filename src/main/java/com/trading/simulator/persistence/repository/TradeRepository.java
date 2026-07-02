// Trade Repository interface

package com.trading.simulator.persistence.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.entity.TradeEntity;
import com.trading.simulator.persistence.enums.TradeSide;

public interface TradeRepository
{
    void save(TradeEntity tradeEntity);

    Optional<TradeEntity> findById(UUID tradeId);

    List<TradeEntity> findByOrderId(UUID orderId);

    List<TradeEntity> findBySimulationId(UUID simulationId);

    List<TradeEntity> findBySymbol(
        UUID simulationId,
        String symbol
    );

    List<TradeEntity> findBySide(
        UUID simulationId,
        TradeSide tradeSide
    );

    List<TradeEntity> findBySymbolAndSide(
        UUID simulationId,
        String symbol,
        TradeSide tradeSide
    );

    List<TradeEntity> findByExecutedBetween(
        UUID simulationId,
        Instant from,
        Instant to
    );
}

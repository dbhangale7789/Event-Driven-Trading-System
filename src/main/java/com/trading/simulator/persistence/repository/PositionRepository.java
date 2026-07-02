// Position Repository interface

package com.trading.simulator.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.entity.PositionEntity;

public interface PositionRepository
{
    void save(PositionEntity positionEntity);

    Optional<PositionEntity> findBySimulationIdAndSymbol(
        UUID simulationId,
        String symbol
    );

    List<PositionEntity> findBySimulationId(UUID simulationId);

    void update(PositionEntity positionEntity);

    boolean delete(
        UUID simulationId,
        String symbol
    );
}

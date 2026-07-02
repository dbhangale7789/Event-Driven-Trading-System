// Account ledger Repository interface

package com.trading.simulator.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.entity.LedgerEntity;
import com.trading.simulator.persistence.enums.EventType;

public interface AccountLedgerRepository
{
    void save (LedgerEntity ledgerEntity);

    Optional<LedgerEntity> findById(UUID ledgerId);

    Optional<LedgerEntity> findByReferenceId(UUID referenceId);

    List<LedgerEntity> findBySimulationId(UUID simulationId);

    List<LedgerEntity> findByEventType(
        UUID simulationId,
        EventType eventType
    );
}

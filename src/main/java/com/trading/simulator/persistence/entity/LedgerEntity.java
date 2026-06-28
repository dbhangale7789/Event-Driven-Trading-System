// DB: account_ledger

package com.trading.simulator.persistence.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.trading.simulator.persistence.enums.EventType;

public record LedgerEntity(
    UUID ledgerId,
    UUID simulationId,
    EventType eventType,
    BigDecimal amount,
    BigDecimal balance,
    UUID referenceId,
    Instant updatedAt
) {
    @Override
    public String toString() {
        return """
                AccountLedgerEntity {
                    ledgerId     = %s
                    simulationId = %s
                    eventType    = %s
                    amount       = %s
                    balance      = %s
                    referenceId  = %s
                    updatedAt    = %s
                }
            """.formatted(
                ledgerId,
                simulationId,
                eventType,
                amount,
                balance,
                referenceId,
                updatedAt
            );
    }
}

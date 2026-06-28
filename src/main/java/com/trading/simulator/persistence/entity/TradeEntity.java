// DB: trades

package com.trading.simulator.persistence.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.trading.simulator.persistence.enums.TradeSide;

public record TradeEntity
(
    UUID tradeId,
    UUID orderId,
    UUID simulationId,
    String symbol,
    TradeSide tradeSide,
    BigDecimal executedPrice,
    int executedQuantity,
    Instant executedAt
) {
    @Override
    public String toString() {
        return """
                TradeEntity {
                    tradeId          = %s
                    orderId          = %s
                    simulationId     = %s
                    symbol           = %s
                    tradeSide        = %s
                    executedPrice    = %s
                    executedQuantity = %d
                    executedAt       = %s
                }
            """.formatted(
                tradeId,
                orderId,
                simulationId,
                symbol,
                tradeSide,
                executedPrice,
                executedQuantity,
                executedAt
            );
    }
}

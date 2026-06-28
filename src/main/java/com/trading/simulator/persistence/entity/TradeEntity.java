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
    String Symbol,
    TradeSide tradeSide,
    BigDecimal executedPrice,
    int executedQuantity,
    Instant executedAt
) {
}

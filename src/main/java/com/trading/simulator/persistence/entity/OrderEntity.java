// DB: orders

package com.trading.simulator.persistence.entity;

import java.time.Instant;
import java.util.UUID;

import com.trading.simulator.persistence.enums.OrderSide;
import com.trading.simulator.persistence.enums.OrderStatus;

public record OrderEntity(
    UUID orderId,
    UUID simulationId,
    UUID clientOrderId,
    String symbol,
    OrderSide orderSide,
    int quantity,
    OrderStatus orderStatus,
    Instant createdAt
) {
}

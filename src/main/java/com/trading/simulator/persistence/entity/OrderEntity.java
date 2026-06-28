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
    @Override
    public String toString() {
        return """
                OrderEntity {
                    orderId       = %s
                    simulationId  = %s
                    clientOrderId = %s
                    symbol        = %s
                    orderSide     = %s
                    quantity      = %d
                    orderStatus   = %s
                    createdAt     = %s
                }
            """.formatted(
                orderId,
                simulationId,
                clientOrderId,
                symbol,
                orderSide,
                quantity,
                orderStatus,
                createdAt
            );
    }
}

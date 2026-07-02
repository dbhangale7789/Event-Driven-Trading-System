// Order Repository interface

package com.trading.simulator.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.entity.OrderEntity;
import com.trading.simulator.persistence.enums.OrderStatus;

public interface OrderRepository
{
    void save(OrderEntity orderEntity);

    Optional<OrderEntity> findById(UUID orderId);

    List<OrderEntity> findBySimulationId(UUID simulationId);

    Optional<OrderEntity> findByClientOrderId(UUID clientOrderId);

    List<OrderEntity> findBySymbol(
        UUID simulationId,
        String symbol
    );

    List<OrderEntity> findByStatus(
        UUID simulationId,
        OrderStatus orderStatus
    );

    List<OrderEntity> findBySymbolAndStatus(
        UUID simulationId,
        String symbol,
        OrderStatus orderStatus
    );

    void update(OrderEntity orderEntity);
}

// Implementation of OrderRepository

package com.trading.simulator.persistence.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.config.ConnectionProvider;
import com.trading.simulator.persistence.entity.OrderEntity;
import com.trading.simulator.persistence.enums.OrderStatus;
import com.trading.simulator.persistence.mapper.RowMapper;
import com.trading.simulator.persistence.repository.OrderRepository;

public final class JdbcOrderRepository implements OrderRepository 
{
    private final ConnectionProvider connectionProvider;
    private final RowMapper<OrderEntity> rowMapper;
    private static final String INSERT_SQL = """
            INSERT INTO orders (
                order_id,
                simulation_id,
                client_order_id,
                symbol,
                side,
                quantity,
                order_status,
                created_at
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;
    private static final String SELECT_BY_ID_SQL = """
            SELECT * FROM orders
            WHERE order_id = ?
        """;
    private static final String SELECT_BY_SIMULATION_ID_SQL = """
            SELECT * FROM orders
            WHERE simulation_id = ?
        """;
    private static final String SELECT_BY_CLIENT_ORDER_ID_SQL = """
            SELECT * FROM orders
            WHERE client_order_id = ?
        """;
    private static final String SELECT_BY_SYMBOL_SQL = """
            SELECT * FROM orders
            WHERE simulation_id = ? AND symbol = ?
        """;
    private static final String SELECT_BY_STATUS_SQL = """
            SELECT * FROM orders
            WHERE simulation_id = ? AND order_status = ?
        """;
    private static final String SELECT_BY_SYMBOL_AND_STATUS_SQL = """
            SELECT * FROM orders
            WHERE simulation_id = ? AND symbol = ? AND order_status = ?
        """;
    private static final String UPDATE_SQL = """
            UPDATE orders
            SET order_status = ?,
                quantity = ?
            WHERE order_id = ?
        """;

    public JdbcOrderRepository(
        ConnectionProvider connectionProvider,
        RowMapper<OrderEntity> rowMapper
    )
    {
        this.connectionProvider = connectionProvider;
        this.rowMapper = rowMapper;
    }

    @Override
    public void save(OrderEntity orderEntity)
    {
        if (orderEntity == null) throw new IllegalArgumentException("OrderEntity cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(INSERT_SQL);
        )
        {
            Timestamp createdAt = Timestamp.from(orderEntity.createdAt());

            stmt.setObject(1, orderEntity.orderId());
            stmt.setObject(2, orderEntity.simulationId());
            stmt.setObject(3, orderEntity.clientOrderId());
            stmt.setString(4, orderEntity.symbol());
            stmt.setString(5, orderEntity.orderSide().toString());
            stmt.setInt(6, orderEntity.quantity());
            stmt.setString(7, orderEntity.orderStatus().toString());
            stmt.setTimestamp(8, createdAt);

            int rows = stmt.executeUpdate();
            if (rows != 1) throw new RuntimeException("Failed to insert order entity" + orderEntity.orderId());
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<OrderEntity> findById(UUID orderId)
    {
        if (orderId == null) throw new IllegalArgumentException("Order ID cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL);
        )
        {
            stmt.setObject(1, orderId);

            try(ResultSet rs = stmt.executeQuery())
            {
                if (rs.next()) return Optional.of(rowMapper.map(rs));
                else return Optional.empty();
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<OrderEntity> findBySimulationId(UUID simulationId)
    {
        List<OrderEntity> orders = new ArrayList<>();

        if (simulationId == null) throw new IllegalArgumentException("Simulation ID cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_SIMULATION_ID_SQL);
        )
        {
            stmt.setObject(1, simulationId);

            try(ResultSet rs = stmt.executeQuery())
            {
                while (rs.next()) orders.add(rowMapper.map(rs));
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }

        return orders;
    }

    @Override
    public Optional<OrderEntity> findByClientOrderId(UUID clientOrderId)
    {
        if (clientOrderId == null) throw new IllegalArgumentException("Client Order ID cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_CLIENT_ORDER_ID_SQL);
        )
        {
            stmt.setObject(1, clientOrderId);

            try(ResultSet rs = stmt.executeQuery())
            {
                if (rs.next()) return Optional.of(rowMapper.map(rs));
                else return Optional.empty();
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<OrderEntity> findBySymbol(UUID simulationId, String symbol)
    {
        List<OrderEntity> orders = new ArrayList<>();

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_SYMBOL_SQL);
        )
        {
            stmt.setObject(1, simulationId);
            stmt.setString(2, symbol);

            try(ResultSet rs = stmt.executeQuery())
            {
                while (rs.next())
                {
                    OrderEntity order = rowMapper.map(rs);
                    if (order.symbol().equals(symbol)) orders.add(order);
                }
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }

        return orders;
    }

    @Override
    public List<OrderEntity> findByStatus(UUID simulationId, OrderStatus orderStatus)
    {
        List<OrderEntity> orders = new ArrayList<>();

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_STATUS_SQL);
        )
        {
            stmt.setObject(1, simulationId);
            stmt.setString(2, orderStatus.toString());

            try(ResultSet rs = stmt.executeQuery())
            {
                while (rs.next())
                {
                    OrderEntity order = rowMapper.map(rs);
                    if (order.orderStatus() == orderStatus) orders.add(order);
                }
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }

        return orders;
    }

    @Override
    public List<OrderEntity> findBySymbolAndStatus(UUID simulationId, String symbol, OrderStatus orderStatus)
    {
        List<OrderEntity> orders = new ArrayList<>();

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_SYMBOL_AND_STATUS_SQL);
        )
        {
            stmt.setObject(1, simulationId);
            stmt.setString(2, symbol);
            stmt.setString(3, orderStatus.toString());

            try(ResultSet rs = stmt.executeQuery())
            {
                while (rs.next())
                {
                    OrderEntity order = rowMapper.map(rs);
                    if (order.symbol().equals(symbol) && order.orderStatus() == orderStatus) orders.add(order);
                }
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }

        return orders;
    }

    @Override
    public void update(OrderEntity orderEntity)
    {
        if (orderEntity == null) throw new IllegalArgumentException("OrderEntity cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL);
        )
        {
            stmt.setString(1, orderEntity.orderStatus().toString());
            stmt.setInt(2, orderEntity.quantity());
            stmt.setObject(3, orderEntity.orderId());

            int rows = stmt.executeUpdate();
            if (rows != 1) throw new RuntimeException("Failed to update order: " + orderEntity.orderId());
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }
}

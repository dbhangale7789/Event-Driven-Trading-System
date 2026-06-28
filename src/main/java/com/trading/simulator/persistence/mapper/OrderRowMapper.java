// DB: orders to OrderEntity
// throws SQLException

package com.trading.simulator.persistence.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import com.trading.simulator.persistence.entity.OrderEntity;
import com.trading.simulator.persistence.enums.OrderSide;
import com.trading.simulator.persistence.enums.OrderStatus;

public final class OrderRowMapper implements RowMapper<OrderEntity>
{
    @Override
    public OrderEntity map(ResultSet rs) throws SQLException
    {
        return new OrderEntity(
            rs.getObject("order_id", UUID.class),
            rs.getObject("simulation_id", UUID.class),
            rs.getObject("client_order_id", UUID.class),
            rs.getString("symbol"),
            OrderSide.valueOf(rs.getString("side")),
            rs.getInt("quantity"),
            OrderStatus.valueOf(rs.getString("order_status")),
            rs.getTimestamp("created_at").toInstant()
        );
    }
}

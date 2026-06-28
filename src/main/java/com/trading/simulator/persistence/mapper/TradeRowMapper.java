// DB: trades to TradeEntity
// throws SQLException

package com.trading.simulator.persistence.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import com.trading.simulator.persistence.entity.TradeEntity;
import com.trading.simulator.persistence.enums.TradeSide;

public final class TradeRowMapper implements RowMapper<TradeEntity>
{
    @Override
    public TradeEntity map(ResultSet rs) throws SQLException
    {
        return new TradeEntity(
            rs.getObject("trade_id", UUID.class),
            rs.getObject("order_id", UUID.class),
            rs.getObject("simulation_id", UUID.class),
            rs.getString("symbol"),
            TradeSide.valueOf(rs.getString("side")),
            rs.getBigDecimal("executed_price"),
            rs.getInt("executed_quantity"),
            rs.getTimestamp("executed_at").toInstant()
        );
    }
}

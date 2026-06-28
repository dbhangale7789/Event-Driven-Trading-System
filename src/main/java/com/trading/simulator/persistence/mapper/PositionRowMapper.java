// DB: positions to PositionEntity
// throws SQLException

package com.trading.simulator.persistence.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import com.trading.simulator.persistence.entity.PositionEntity;

public final class PositionRowMapper implements RowMapper<PositionEntity>
{
    @Override
    public PositionEntity map(ResultSet rs) throws SQLException
    {
        return new PositionEntity(
            rs.getObject("simulation_id", UUID.class),
            rs.getString("symbol"),
            rs.getInt("quantity"),
            rs.getBigDecimal("avg_price"),
            rs.getTimestamp("updated_at").toInstant()
        );
    }
}

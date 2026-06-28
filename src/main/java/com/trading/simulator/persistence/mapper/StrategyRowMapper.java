// DB: strategies to StrategyEntity
// throws SQLException

package com.trading.simulator.persistence.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import com.trading.simulator.persistence.entity.StrategyEntity;

public final class StrategyRowMapper implements RowMapper<StrategyEntity>
{
    @Override
    public StrategyEntity map(ResultSet rs) throws SQLException
    {
        return new StrategyEntity(
            rs.getObject("strategy_id", UUID.class),
            rs.getObject("simulation_id", UUID.class),
            rs.getString("strategy_name")
        );
    }
}

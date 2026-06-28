// DB: strategy_symbols to StrategySymbolEntity
// throws SQLException

package com.trading.simulator.persistence.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import com.trading.simulator.persistence.entity.StrategySymbolEntity;

public final class StrategySymbolRowMapper implements RowMapper<StrategySymbolEntity>
{
    @Override
    public StrategySymbolEntity map(ResultSet rs) throws SQLException
    {
        return new StrategySymbolEntity(
            rs.getObject("strategy_id", UUID.class),
            rs.getString("symbol")
        );
    }
}

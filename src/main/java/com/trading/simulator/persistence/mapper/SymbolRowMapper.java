// DB: symbols to SymbolEntity
// throws SQLException

package com.trading.simulator.persistence.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.trading.simulator.persistence.entity.SymbolEntity;

public final class SymbolRowMapper implements RowMapper<SymbolEntity>
{
    @Override
    public SymbolEntity map(ResultSet rs) throws SQLException
    {
        return new SymbolEntity(
            rs.getString("symbol"),
            rs.getString("symbol_description"),
            rs.getInt("tick_rate")
        );
    }
    
}

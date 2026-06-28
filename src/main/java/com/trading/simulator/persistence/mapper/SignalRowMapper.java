// DB: signals to SignalEntity
// throws SQLException

package com.trading.simulator.persistence.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import com.trading.simulator.persistence.entity.SignalEntity;
import com.trading.simulator.persistence.enums.SignalType;

public final class SignalRowMapper implements RowMapper<SignalEntity>
{
    @Override
    public SignalEntity map(ResultSet rs) throws SQLException
    {
        return new SignalEntity(
            rs.getObject("signal_id", UUID.class),
            rs.getObject("simulation_id", UUID.class),
            rs.getObject("strategy_id", UUID.class),
            rs.getString("symbol"),
            SignalType.valueOf(rs.getString("signal_type")),
            rs.getTimestamp("created_at").toInstant()
        );
    }
}

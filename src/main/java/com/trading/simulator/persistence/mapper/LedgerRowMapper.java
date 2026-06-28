// DB: account_ledger to LedgerEntity
// throws SQLException

package com.trading.simulator.persistence.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import com.trading.simulator.persistence.entity.LedgerEntity;
import com.trading.simulator.persistence.enums.EventType;

public final class LedgerRowMapper implements RowMapper<LedgerEntity>
{
    @Override
    public LedgerEntity map(ResultSet rs) throws SQLException
    {
        return new LedgerEntity(
            rs.getObject("ledger_id", UUID.class),
            rs.getObject("simulation_id", UUID.class),
            EventType.valueOf(rs.getString("event_type")),
            rs.getBigDecimal("amount"),
            rs.getBigDecimal("balance"),
            rs.getObject("reference_id", UUID.class),
            rs.getTimestamp("updated_at").toInstant()
        );
    }
}

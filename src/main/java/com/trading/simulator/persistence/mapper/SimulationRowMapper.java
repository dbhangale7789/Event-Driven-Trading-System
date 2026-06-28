// DB: simulations to SimualtionEntity
// throws SQLException

package com.trading.simulator.persistence.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import com.trading.simulator.persistence.entity.SimulationEntity;
import com.trading.simulator.persistence.enums.SimulationStatus;

public final class SimulationRowMapper implements RowMapper<SimulationEntity>
{
    @Override
    public SimulationEntity map(ResultSet rs) throws SQLException
    {
        var endTime = rs.getTimestamp("end_time");

        return new SimulationEntity(
            rs.getObject("simulation_id", UUID.class),
            rs.getTimestamp("start_time").toInstant(),
            endTime == null ? null : endTime.toInstant(),
            rs.getBigDecimal("initial_capital"),
            SimulationStatus.valueOf(rs.getString("simulation_status"))
        );
    }
}

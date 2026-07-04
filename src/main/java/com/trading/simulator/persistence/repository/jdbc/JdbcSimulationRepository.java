// JDBC implementaion of SimulationRepository

package com.trading.simulator.persistence.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.config.ConnectionProvider;
import com.trading.simulator.persistence.entity.SimulationEntity;
import com.trading.simulator.persistence.mapper.RowMapper;
import com.trading.simulator.persistence.repository.SimulationRepository;

public final class JdbcSimulationRepository implements SimulationRepository
{
    private final ConnectionProvider connectionProvider;
    private final RowMapper<SimulationEntity> rowMapper;
    private static final String INSERT_SQL = """
            INSERT INTO simulations (
                simulation_id,
                start_time,
                end_time,
                initial_capital,
                simulation_status
            )
            VALUES (?, ?, ?, ?, ?)
        """;
    private static final String SELECT_BY_ID_SQL = """
            SELECT * FROM simulations
            WHERE simulation_id = ?
        """;
    private static final String SELECT_ALL_SQL = """
            SELECT * FROM simulations
        """;
    
    private static final String UPDATE_SQL = """
            UPDATE simulations
            SET start_time = ?,
                end_time = ?,
                initial_capital = ?,
                simulation_status = ?
            WHERE simulation_id = ?
        """;
    
    private static final String DELETE_SQL = """
            DELETE FROM simulations
            WHERE simulation_id = ?
        """;

    public JdbcSimulationRepository(
        ConnectionProvider connectionProvider,
        RowMapper<SimulationEntity> rowMapper
    )
    {
        this.connectionProvider = connectionProvider;
        this.rowMapper = rowMapper;
    }

    private Timestamp toTimestamp(Instant instant) {
        return instant != null ? Timestamp.from(instant) : null;
    }

    @Override
    public void save(SimulationEntity simulationEntity)
    {
        if (simulationEntity == null) throw new IllegalArgumentException("SimulationEntity cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(INSERT_SQL);
        )
        {
            stmt.setObject(1, simulationEntity.simulationId());
            stmt.setTimestamp(2, toTimestamp(simulationEntity.startTime()));
            stmt.setTimestamp(3, toTimestamp(simulationEntity.endTime()));
            stmt.setBigDecimal(4, simulationEntity.initialCapital());
            stmt.setString(5, simulationEntity.simulationStatus().name());

            int rows = stmt.executeUpdate();
            if (rows != 1) throw new RuntimeException("Failed to insert simulation entity" + simulationEntity.simulationId());
        }
        catch (SQLException e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<SimulationEntity> findById(UUID simulationId) {
        if (simulationId == null) throw new IllegalArgumentException("Simulation ID cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL);
        )
        {
            stmt.setObject(1, simulationId);

            try(ResultSet rs = stmt.executeQuery())
            {
                if (rs.next()) return Optional.of(rowMapper.map(rs));
                return Optional.empty();
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<SimulationEntity> findAll() {
        List<SimulationEntity> simulations = new ArrayList<>();
        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
            ResultSet rs = stmt.executeQuery();
        )
        {
            while (rs.next()) simulations.add(rowMapper.map(rs));
        }
        catch (SQLException e)
        {
            throw new RuntimeException(e);
        }
        return simulations;
    }

    @Override
    public void update(SimulationEntity simulationEntity) {
        if (simulationEntity == null) throw new IllegalArgumentException("SimulationEntity cannot be null");
        
        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL);
        )
        {
            stmt.setTimestamp(1, toTimestamp(simulationEntity.startTime()));
            stmt.setTimestamp(2, toTimestamp(simulationEntity.endTime()));
            stmt.setBigDecimal(3, simulationEntity.initialCapital());
            stmt.setString(4, simulationEntity.simulationStatus().name());
            stmt.setObject(5, simulationEntity.simulationId());

            int rows = stmt.executeUpdate();
            if (rows != 1) throw new RuntimeException("Failed to update simulation entity");
        }
        catch (SQLException e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean delete(UUID simulationId) {
        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(DELETE_SQL);
        )
        {
            stmt.setObject(1, simulationId);

            int rows = stmt.executeUpdate();
            return rows == 1;
        }
        catch (SQLException e)
        {
            throw new RuntimeException(e);
        }
    }
}

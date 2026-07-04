// JDBC implementation of the SimulationRepository interface

package com.trading.simulator.persistence.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.config.ConnectionProvider;
import com.trading.simulator.persistence.entity.StrategyEntity;
import com.trading.simulator.persistence.mapper.RowMapper;
import com.trading.simulator.persistence.repository.StrategyRepository;

public final class JdbcStrategyRepository implements StrategyRepository
{
    private final ConnectionProvider connectionProvider;
    private final RowMapper<StrategyEntity> rowMapper;
    private static final String INSERT_SQL = """
            INSERT INTO strategies (
                strategy_id,
                simulation_id,
                strategy_name
            )
            VALUES (?, ?, ?)
        """;
    private static final String SELECT_BY_ID_SQL = """
            SELECT * FROM strategies
            WHERE strategy_id = ?
        """;
    private static final String UPDATE_SQL = """
            UPDATE strategies
            SET strategy_name = ?
            WHERE strategy_id = ?
        """;
    private static final String DELETE_SQL = """
            DELETE FROM strategies
            WHERE strategy_id = ?
        """;
    private static final String SELECT_BY_SIMULATION_ID_SQL = """
            SELECT * FROM strategies
            WHERE simulation_id = ?
        """;

    public JdbcStrategyRepository(
        ConnectionProvider connectionProvider,
        RowMapper<StrategyEntity> rowMapper
    )
    {
        this.connectionProvider = connectionProvider;
        this.rowMapper = rowMapper;
    }

    @Override
    public void save(StrategyEntity strategyEntity)
    {
        if (strategyEntity == null) throw new IllegalArgumentException("StrategyEntity cannot be null");
        
        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(INSERT_SQL)
        )
        {
            stmt.setObject(1, strategyEntity.strategyId());
            stmt.setObject(2, strategyEntity.simulationId());
            stmt.setString(3, strategyEntity.strategyName());

            int rows = stmt.executeUpdate();
            if (rows != 1) throw new RuntimeException("Failed to insert strategy entity" + strategyEntity.strategyId());
        }
        catch (Exception e)
        {
            throw new RuntimeException("Error saving strategy entity: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<StrategyEntity> findById(UUID strategyId)
    {
        if (strategyId == null) throw new IllegalArgumentException("Strategy ID cannot be null");
        
        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)
        )
        {
            stmt.setObject(1, strategyId);

            try(ResultSet rs = stmt.executeQuery())
            {
                if (rs.next()) return Optional.of(rowMapper.map(rs));
                else return Optional.empty();
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException("Error finding strategy entity by ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<StrategyEntity> findBySimulationId(UUID simulationId)
    {
        if (simulationId == null) throw new IllegalArgumentException("Simulation ID cannot be null");

        List<StrategyEntity> strategies = new ArrayList<>();
        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_SIMULATION_ID_SQL)
        )
        {
            stmt.setObject(1, simulationId);

            try(ResultSet rs = stmt.executeQuery())
            {
                while (rs.next()) strategies.add(rowMapper.map(rs));
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException("Error finding strategy entities by simulation ID: " + e.getMessage(), e);
        }

        return strategies;
    }

    @Override
    public void update(StrategyEntity strategyEntity)
    {
        if (strategyEntity == null) throw new IllegalArgumentException("StrategyEntity cannot be null");
        
        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)
        )
        {
            stmt.setString(1, strategyEntity.strategyName());
            stmt.setObject(2, strategyEntity.strategyId());

            int rows = stmt.executeUpdate();
            if (rows != 1) throw new RuntimeException("Failed to update strategy entity" + strategyEntity.strategyId());
        }
        catch (Exception e)
        {
            throw new RuntimeException("Error updating strategy entity: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(UUID strategyId)
    {
        if (strategyId == null) throw new IllegalArgumentException("Strategy ID cannot be null");
        
        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(DELETE_SQL);
        )
        {
            stmt.setObject(1, strategyId);

            int rows = stmt.executeUpdate();
            return rows == 1;
        }
        catch (Exception e)
        {
            throw new RuntimeException("Error deleting strategy entity: " + e.getMessage(), e);
        }
    }
}

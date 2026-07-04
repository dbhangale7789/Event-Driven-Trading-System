// Implementaion of the SimulationRepository interface

package com.trading.simulator.persistence.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.config.ConnectionProvider;
import com.trading.simulator.persistence.entity.SignalEntity;
import com.trading.simulator.persistence.mapper.RowMapper;
import com.trading.simulator.persistence.repository.SignalRepository;

public final class JdbcSignalRepository implements SignalRepository
{
    private final ConnectionProvider connectionProvider;
    private final RowMapper<SignalEntity> rowMapper;
    private static final String INSERT_SQL = """
            INSERT INTO signals (
                signal_id,
                simulation_id,
                strategy_id,
                symbol,
                signal_type,
                created_at
            )
            VALUES (?, ?, ?, ?, ?, ?)
        """;
    private static final String SELECT_BY_ID_SQL = """
            SELECT * FROM signals
            WHERE signal_id = ?
        """;
    private static final String SELECT_BY_SIMULATION_ID_SQL = """
            SELECT * FROM signals
            WHERE simulation_id = ?
        """;
    private static final String SELECT_BY_STRATEGY_ID_SQL = """
            SELECT * FROM signals
            WHERE strategy_id = ?
        """;

    private static final String SELECT_BY_SYMBOL_SQL = """
            SELECT * FROM signals
            WHERE simulation_id = ? AND symbol = ?
        """;

    public JdbcSignalRepository(
        ConnectionProvider connectionProvider,
        RowMapper<SignalEntity> rowMapper
    )
    {
        this.connectionProvider = connectionProvider;
        this.rowMapper = rowMapper;
    }

    @Override
    public void save(SignalEntity signalEntity)
    {
        if (signalEntity == null) throw new IllegalArgumentException("SignalEntity cannot be null");

        Timestamp createdAt = signalEntity.createdAt() != null ? Timestamp.from(signalEntity.createdAt()) : null;

        try(
            Connection connection = connectionProvider.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(INSERT_SQL)
        )
        {
            preparedStatement.setObject(1, signalEntity.signalId());
            preparedStatement.setObject(2, signalEntity.simulationId());
            preparedStatement.setObject(3, signalEntity.strategyId());
            preparedStatement.setString(4, signalEntity.symbol());
            preparedStatement.setObject(5, signalEntity.signalType().toString());
            preparedStatement.setTimestamp(6, createdAt);

            int rows = preparedStatement.executeUpdate();
            if (rows != 1) throw new RuntimeException("Failed to insert SignalEntity: " + signalEntity.signalId());
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Error saving SignalEntity to the database", e);
        }
    }
    
    @Override
    public Optional<SignalEntity> findById(UUID signalId)
    {
        if (signalId == null) throw new IllegalArgumentException("Signal ID cannot be null");

        try(
            Connection connection = connectionProvider.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(SELECT_BY_ID_SQL)
        )
        {
            preparedStatement.setObject(1, signalId);

            try (ResultSet resultSet = preparedStatement.executeQuery())
            {
                if (resultSet.next()) return Optional.of(rowMapper.map(resultSet));
                else return Optional.empty();
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Error retrieving SignalEntity from the database", e);
        }
    }

    @Override
    public List<SignalEntity> findBySimulationId(UUID simulationId)
    {
        List<SignalEntity> signals = new ArrayList<>();

        try(
            Connection connection = connectionProvider.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(SELECT_BY_SIMULATION_ID_SQL)
        )
        {
            preparedStatement.setObject(1, simulationId);

            try (ResultSet resultSet = preparedStatement.executeQuery())
            {
                while (resultSet.next()) signals.add(rowMapper.map(resultSet));
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Error retrieving SignalEntity from the database", e);
        }

        return signals;
    }

    @Override
    public List<SignalEntity> findByStrategyId(UUID strategyId)
    {
        List<SignalEntity> signals = new ArrayList<>();

        try(
            Connection connection = connectionProvider.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(SELECT_BY_STRATEGY_ID_SQL)
        )
        {
            preparedStatement.setObject(1, strategyId);

            try (ResultSet resultSet = preparedStatement.executeQuery())
            {
                while (resultSet.next()) signals.add(rowMapper.map(resultSet));
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Error retrieving SignalEntity from the database", e);
        }

        return signals;
    }

    @Override
    public List<SignalEntity> findBySymbol(UUID simulationId, String symbol)
    {
        List<SignalEntity> signals = new ArrayList<>();

        try(
            Connection connection = connectionProvider.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(SELECT_BY_SYMBOL_SQL)
        )
        {
            preparedStatement.setObject(1, simulationId);
            preparedStatement.setString(2, symbol);

            try (ResultSet resultSet = preparedStatement.executeQuery())
            {
                while (resultSet.next()) signals.add(rowMapper.map(resultSet));
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Error retrieving SignalEntity from the database", e);
        }

        return signals;
    }

}

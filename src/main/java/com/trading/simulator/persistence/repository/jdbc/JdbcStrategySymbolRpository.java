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
import com.trading.simulator.persistence.entity.StrategySymbolEntity;
import com.trading.simulator.persistence.mapper.RowMapper;
import com.trading.simulator.persistence.repository.StrategySymbolRepository;

public final class JdbcStrategySymbolRpository implements StrategySymbolRepository
{
    private final ConnectionProvider connectionProvider;
    private final RowMapper<StrategySymbolEntity> rowMapper;
    private static final String INSERT_SQL = """
            INSERT INTO strategy_symbols (
                strategy_id,
                symbol
            )
            VALUES (?, ?)
        """;
    private static final String SELECT_BY_STRATEGY_ID_SQL = """
            SELECT * FROM strategy_symbols
            WHERE strategy_id = ?
        """;
    private static final String SELECT_BY_ID_SQL = """
            SELECT * FROM strategy_symbols
            WHERE strategy_id = ? AND symbol = ?
        """;
    private static final String DELETE_SQL = """
            DELETE FROM strategy_symbols
            WHERE strategy_id = ? AND symbol = ?
        """;
    private static final String DELETE_ALL_BY_STRATEGY_ID_SQL = """
            DELETE FROM strategy_symbols
            WHERE strategy_id = ?
        """;

    public JdbcStrategySymbolRpository(
        ConnectionProvider connectionProvider,
        RowMapper<StrategySymbolEntity> rowMapper
    )
    {
        this.connectionProvider = connectionProvider;
        this.rowMapper = rowMapper;
    }

    @Override
    public void save(StrategySymbolEntity strategySymbolEntity)
    {
        if (strategySymbolEntity == null) throw new IllegalArgumentException("StrategySymbolEntity cannot be null");

        try(
            Connection connection = connectionProvider.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(INSERT_SQL)
        ) {
            preparedStatement.setObject(1, strategySymbolEntity.strategyId());
            preparedStatement.setString(2, strategySymbolEntity.symbol());

            int rows = preparedStatement.executeUpdate();
            if (rows != 1) throw new RuntimeException("Failed to insert StrategySymbolEntity: " + strategySymbolEntity);
        } catch (Exception e)
        {
            throw new RuntimeException("Error saving StrategySymbolEntity", e);
        }
    }

    @Override
    public List<StrategySymbolEntity> findByStrategyId(UUID strategyId)
    {
        if (strategyId == null) throw new IllegalArgumentException("Strategy ID cannot be null");

        List<StrategySymbolEntity> strategySymbols = new ArrayList<>();

        try(
            Connection connection = connectionProvider.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(SELECT_BY_STRATEGY_ID_SQL)
        )
        {
            preparedStatement.setObject(1, strategyId);

            try(
                ResultSet resultSet = preparedStatement.executeQuery();
            )
            {
                while (resultSet.next()) strategySymbols.add(rowMapper.map(resultSet));
            }
        } catch (Exception e)
        {
            throw new RuntimeException("Error retrieving StrategySymbolEntities by strategyId: " + strategyId, e);
        }

        return strategySymbols;
    }

    @Override
    public Optional<StrategySymbolEntity> findById(UUID strategyId, String symbol)
    {
        if (strategyId == null || symbol == null) throw new IllegalArgumentException("Strategy ID and Symbol cannot be null");

        try(
            Connection connection = connectionProvider.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(SELECT_BY_ID_SQL)
        )
        {
            preparedStatement.setObject(1, strategyId);
            preparedStatement.setString(2, symbol);

            try(
                ResultSet resultSet = preparedStatement.executeQuery();
            )
            {
                if (resultSet.next()) return Optional.of(rowMapper.map(resultSet));
                else return Optional.empty();
            }
        } catch (Exception e)
        {
            throw new RuntimeException("Error retrieving StrategySymbolEntity by strategyId: " + strategyId + " and symbol: " + symbol, e);
        }
    }

    @Override
    public boolean delete(UUID strategyId, String symbol)
    {
        if (strategyId == null || symbol == null) throw new IllegalArgumentException("Strategy ID and Symbol cannot be null");

        try(
            Connection connection = connectionProvider.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(DELETE_SQL)
        )
        {
            preparedStatement.setObject(1, strategyId);
            preparedStatement.setString(2, symbol);

            int rows = preparedStatement.executeUpdate();
            return rows == 1;
        } catch (Exception e)
        {
            throw new RuntimeException("Error deleting StrategySymbolEntity by strategyId: " + strategyId + " and symbol: " + symbol, e);
        }
    }

    @Override
    public boolean deleteAllByStrategyId(UUID strategyId)
    {
        if (strategyId == null) throw new IllegalArgumentException("Strategy ID cannot be null");

        try(
            Connection connection = connectionProvider.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(DELETE_ALL_BY_STRATEGY_ID_SQL)
        )
        {
            preparedStatement.setObject(1, strategyId);

            int rows = preparedStatement.executeUpdate();
            return rows > 0;
        } catch (Exception e)
        {
            throw new RuntimeException("Error deleting StrategySymbolEntities by strategyId: " + strategyId, e);
        }
    }
}

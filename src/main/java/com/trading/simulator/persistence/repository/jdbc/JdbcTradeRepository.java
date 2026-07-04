// Implementation of the TradeRepository interface

package com.trading.simulator.persistence.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.config.ConnectionProvider;
import com.trading.simulator.persistence.entity.TradeEntity;
import com.trading.simulator.persistence.enums.TradeSide;
import com.trading.simulator.persistence.mapper.RowMapper;
import com.trading.simulator.persistence.repository.TradeRepository;

public final class JdbcTradeRepository implements TradeRepository
{
    private final ConnectionProvider connectionProvider;
    private final RowMapper<TradeEntity> rowMapper;
    private static final String INSERT_SQL = """
            INSERT INTO trades (
                trade_id,
                order_id,
                simulation_id,
                symbol,
                side,
                executed_price,
                executed_quantity,
                executed_at
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;
    private static final String SELECT_BY_ID_SQL = """
            SELECT * FROM trades
            WHERE trade_id = ?
        """;
    private static final String SELECT_BY_ORDER_ID_SQL = """
            SELECT * FROM trades
            WHERE order_id = ?
        """;
    private static final String SELECT_BY_SIMULATION_ID_SQL = """
            SELECT * FROM trades
            WHERE simulation_id = ?
        """;
    private final String SELECT_BY_SYMBOL_SQL = """
            SELECT * FROM trades
            WHERE simulation_id = ? AND symbol = ?
        """;
    private final String SELECT_BY_SIDE_SQL = """
            SELECT * FROM trades
            WHERE simulation_id = ? AND side = ?
        """;
    private final String SELECT_BY_SYMBOL_AND_SIDE_SQL = """
            SELECT * FROM trades
            WHERE simulation_id = ? AND symbol = ? AND side = ?
        """;
    private final String SELECT_BY_EXECUTED_BETWEEN_SQL = """
            SELECT * FROM trades
            WHERE simulation_id = ? AND executed_at BETWEEN ? AND ?
        """;

    public JdbcTradeRepository(
        ConnectionProvider connectionProvider,
        RowMapper<TradeEntity> rowMapper
    )
    {
        this.connectionProvider = connectionProvider;
        this.rowMapper = rowMapper;
    }

    @Override
    public void save(TradeEntity tradeEntity)
    {
        if (tradeEntity == null) throw new IllegalArgumentException("TradeEntity cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(INSERT_SQL)
        )
        {
            Timestamp executedAt = Timestamp.from(tradeEntity.executedAt());

            stmt.setObject(1, tradeEntity.tradeId());
            stmt.setObject(2, tradeEntity.orderId());
            stmt.setObject(3, tradeEntity.simulationId());
            stmt.setString(4, tradeEntity.symbol());
            stmt.setString(5, tradeEntity.tradeSide().toString());
            stmt.setBigDecimal(6, tradeEntity.executedPrice());
            stmt.setInt(7, tradeEntity.executedQuantity());
            stmt.setTimestamp(8, executedAt);

            int rows = stmt.executeUpdate();
            if (rows != 1) throw new RuntimeException("Failed to insert trade entity" + tradeEntity.tradeId());
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<TradeEntity> findById(UUID tradeId)
    {
        if (tradeId == null) throw new IllegalArgumentException("Trade ID cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL);
        )
        {
            stmt.setObject(1, tradeId);

            try(ResultSet rs = stmt.executeQuery())
            {
                if (rs.next()) return Optional.of(rowMapper.map(rs));
                else return Optional.empty();
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }

    }

    @Override
    public List<TradeEntity> findByOrderId(UUID orderId)
    {
        List<TradeEntity> trades = new ArrayList<>();

        if (orderId == null) throw new IllegalArgumentException("Order ID cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ORDER_ID_SQL);
        )
        {
            stmt.setObject(1, orderId);

            try(ResultSet rs = stmt.executeQuery())
            {
                while (rs.next()) trades.add(rowMapper.map(rs));
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }

        return trades;
    }

    @Override
    public List<TradeEntity> findBySimulationId(UUID simulationId)
    {
        List<TradeEntity> trades = new ArrayList<>();

        if (simulationId == null) throw new IllegalArgumentException("Simulation ID cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_SIMULATION_ID_SQL);
        )
        {
            stmt.setObject(1, simulationId);

            try(ResultSet rs = stmt.executeQuery())
            {
                while (rs.next()) trades.add(rowMapper.map(rs));
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }

        return trades;
    }

    @Override
    public List<TradeEntity> findBySymbol(UUID simulationId, String symbol)
    {
        List<TradeEntity> trades = new ArrayList<>();

        if (simulationId == null) throw new IllegalArgumentException("Simulation ID cannot be null");
        if (symbol == null) throw new IllegalArgumentException("Symbol cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_SYMBOL_SQL);
        )
        {
            stmt.setObject(1, simulationId);
            stmt.setString(2, symbol);

            try(ResultSet rs = stmt.executeQuery())
            {
                while (rs.next()) trades.add(rowMapper.map(rs));
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }

        return trades;
    }

    @Override
    public List<TradeEntity> findBySide(UUID simulationId, TradeSide tradeSide)
    {
        List<TradeEntity> trades = new ArrayList<>();

        if (simulationId == null) throw new IllegalArgumentException("Simulation ID cannot be null");
        if (tradeSide == null) throw new IllegalArgumentException("TradeSide cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_SIDE_SQL);
        )
        {
            stmt.setObject(1, simulationId);
            stmt.setString(2, tradeSide.toString());

            try(ResultSet rs = stmt.executeQuery())
            {
                while (rs.next()) trades.add(rowMapper.map(rs));
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }

        return trades;
    }

    @Override
    public List<TradeEntity> findBySymbolAndSide(UUID simulationId, String symbol, TradeSide tradeSide)
    {
        List<TradeEntity> trades = new ArrayList<>();

        if (simulationId == null) throw new IllegalArgumentException("Simulation ID cannot be null");
        if (symbol == null) throw new IllegalArgumentException("Symbol cannot be null");
        if (tradeSide == null) throw new IllegalArgumentException("TradeSide cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_SYMBOL_AND_SIDE_SQL);
        )
        {
            stmt.setObject(1, simulationId);
            stmt.setString(2, symbol);
            stmt.setString(3, tradeSide.toString());

            try(ResultSet rs = stmt.executeQuery())
            {
                while (rs.next()) trades.add(rowMapper.map(rs));
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }

        return trades;
    }

    @Override
    public List<TradeEntity> findByExecutedBetween(UUID simulationId, Instant from, Instant to)
    {
        List<TradeEntity> trades = new ArrayList<>();

        if (simulationId == null) throw new IllegalArgumentException("Simulation ID cannot be null");
        if (from == null || to == null) throw new IllegalArgumentException("From and To timestamps cannot be null");

        Timestamp fromTimestamp = Timestamp.from(from);
        Timestamp toTimestamp = Timestamp.from(to);

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_EXECUTED_BETWEEN_SQL);
        )
        {
            stmt.setObject(1, simulationId);
            stmt.setTimestamp(2, fromTimestamp);
            stmt.setTimestamp(3, toTimestamp);

            try(ResultSet rs = stmt.executeQuery())
            {
                while (rs.next()) trades.add(rowMapper.map(rs));
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }

        return trades;
    }
}

// JDBC implementation of the SymbolRepository interface, responsible for managing symbol data in the database.

package com.trading.simulator.persistence.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.trading.simulator.persistence.config.ConnectionProvider;
import com.trading.simulator.persistence.entity.SymbolEntity;
import com.trading.simulator.persistence.mapper.RowMapper;
import com.trading.simulator.persistence.repository.SymbolRepository;

public final class JdbcSymbolRepository implements SymbolRepository
{ 
    private final ConnectionProvider connectionProvider;
    private final RowMapper<SymbolEntity> rowMapper;
    private static final String INSERT_SQL = """
            INSERT INTO symbols (
                symbol,
                symbol_description,
                tick_rate
            )
            VALUES (?, ?, ?)
        """;
    private static final String SELECT_BY_SYMBOL_SQL = """
            SELECT * FROM symbols
            WHERE symbol = ?
        """;
    private static final String SELECT_ALL_SQL = """
            SELECT * FROM symbols
        """;
    private static final String UPDATE_SQL = """
            UPDATE symbols
            SET symbol_description = ?,
                tick_rate = ?
            WHERE symbol = ?
        """;
    private static final String DELETE_SQL = """
            DELETE FROM symbols
            WHERE symbol = ?
        """;

    public JdbcSymbolRepository(
        ConnectionProvider connectionProvider,
        RowMapper<SymbolEntity> rowMapper
    )
    {
        this.connectionProvider = connectionProvider;
        this.rowMapper = rowMapper;
    }

    @Override
    public void save(SymbolEntity symbolEntity) {
        if (symbolEntity == null) throw new IllegalArgumentException("SymbolEntity cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(INSERT_SQL);
        ) {
            stmt.setString(1, symbolEntity.symbol());
            stmt.setString(2, symbolEntity.symbolDescription());
            stmt.setInt(3, symbolEntity.tickRate());
            int rows = stmt.executeUpdate();
            if (rows != 1) throw new RuntimeException("Failed to insert symbol: " + symbolEntity.symbol());
        } catch (Exception e) {
            throw new RuntimeException("Error saving symbol: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<SymbolEntity> findBySymbol(String symbol) {
        if (symbol == null) throw new IllegalArgumentException("Symbol cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_SYMBOL_SQL);
        ) 
        {
            stmt.setString(1, symbol);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) return Optional.of(rowMapper.map(rs));
            else return Optional.empty();
        } catch (Exception e)
        {
            throw new RuntimeException("Error finding symbol: " + e.getMessage(), e);
        }
    }

    @Override
    public List<SymbolEntity> findAll() {
        List<SymbolEntity> symbols = new ArrayList<>();
        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_ALL_SQL);
            ResultSet rs = stmt.executeQuery();
        ) 
        {
            while (rs.next()) symbols.add(rowMapper.map(rs));
        }
        catch (Exception e)
        {
            throw new RuntimeException("Error retrieving all symbols: " + e.getMessage(), e);
        }
        return symbols;
    }

    @Override
    public void update(SymbolEntity symbolEntity) {
        if (symbolEntity == null) throw new IllegalArgumentException("SymbolEntity cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL);
        ) 
        {
            stmt.setString(1, symbolEntity.symbolDescription());
            stmt.setInt(2, symbolEntity.tickRate());
            stmt.setString(3, symbolEntity.symbol());

            int rows = stmt.executeUpdate();
            if (rows != 1) throw new RuntimeException("Failed to update symbol: " + symbolEntity.symbol());
        } 
        catch (Exception e) 
        {
            throw new RuntimeException("Error updating symbol: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(String symbol) {
        if (symbol == null) throw new IllegalArgumentException("Symbol cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(DELETE_SQL);
        )
        {
            stmt.setString(1, symbol);

            int rows = stmt.executeUpdate();
            return rows == 1;
        }
        catch (Exception e)
        {
            throw new RuntimeException("Error deleting symbol: " + e.getMessage(), e);
        }
    }
    
}

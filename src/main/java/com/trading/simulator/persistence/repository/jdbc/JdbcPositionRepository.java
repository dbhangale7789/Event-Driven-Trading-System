// Implementation of PositionRepository

package com.trading.simulator.persistence.repository.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.config.ConnectionProvider;
import com.trading.simulator.persistence.entity.PositionEntity;
import com.trading.simulator.persistence.mapper.RowMapper;
import com.trading.simulator.persistence.repository.PositionRepository;

public final class JdbcPositionRepository implements PositionRepository
{
    private final ConnectionProvider connectionProvider;
    private final RowMapper<PositionEntity> rowMapper;
    private static final String INSERT_SQL = """
            INSERT INTO positions (
                simulation_id,
                symbol,
                quantity,
                avg_price,
                updated_at
            )
            VALUES (?, ?, ?, ?, ?)
        """;
    private static final String SELECT_BY_SIMULATION_ID_AND_SYMBOL_SQL = """
            SELECT * FROM positions
            WHERE simulation_id = ? AND symbol = ?
        """;
    private static final String SELECT_BY_SIMULATION_ID_SQL = """
            SELECT * FROM positions
            WHERE simulation_id = ?
        """;
    private static final String UPDATE_SQL = """
            UPDATE positions
            SET quantity = ?,
                avg_price = ?,
                updated_at = ?
            WHERE simulation_id = ? AND symbol = ?
        """;
    private static final String DELETE_SQL = """
            DELETE FROM positions
            WHERE simulation_id = ? AND symbol = ?
        """;

    public JdbcPositionRepository(
        ConnectionProvider connectionProvider,
        RowMapper<PositionEntity> rowMapper
    )
    {
        this.connectionProvider = connectionProvider;
        this.rowMapper = rowMapper;
    }

    @Override
    public void save(PositionEntity positionEntity)
    {
        if (positionEntity == null) throw new IllegalArgumentException("PositionEntity cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(INSERT_SQL)
        )
        {
            Timestamp updatedAt = Timestamp.from(positionEntity.updatedAt());
            
            stmt.setObject(1, positionEntity.simulationId());
            stmt.setString(2, positionEntity.symbol());
            stmt.setInt(3, positionEntity.quantity());
            stmt.setBigDecimal(4, positionEntity.avgPrice());
            stmt.setTimestamp(5, updatedAt);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) throw new RuntimeException("Failed to insert PositionEntity into database");
        }
        catch (Exception e)
        {
            throw new RuntimeException("Error saving PositionEntity", e);
        }
    }

    @Override
    public Optional<PositionEntity> findBySimulationIdAndSymbol(UUID simulationId, String symbol)
    {
        if (simulationId == null) throw new IllegalArgumentException("Simulation ID cannot be null");
        if (symbol == null) throw new IllegalArgumentException("Symbol cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_SIMULATION_ID_AND_SYMBOL_SQL)
        )
        {
            stmt.setObject(1, simulationId);
            stmt.setString(2, symbol);

            try (ResultSet rs = stmt.executeQuery())
            {
                if (rs.next()) return Optional.of(rowMapper.map(rs));
                else return Optional.empty();
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException("Error finding PositionEntity by simulationId and symbol", e);
        }
    }

    @Override
    public List<PositionEntity> findBySimulationId(UUID simulationId)
    {
        List<PositionEntity> positions = new ArrayList<>();

        if (simulationId == null) throw new IllegalArgumentException("Simulation ID cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_SIMULATION_ID_SQL);
        )
        {
            stmt.setObject(1, simulationId);

            try (ResultSet rs = stmt.executeQuery())
            {
                while (rs.next()) positions.add(rowMapper.map(rs));
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException("Error finding PositionEntities by simulationId", e);
        }

        return positions;
    }

    @Override
    public void update(PositionEntity positionEntity)
    {
        if (positionEntity == null) throw new IllegalArgumentException("PositionEntity cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)
        )
        {
            Timestamp updatedAt = Timestamp.from(positionEntity.updatedAt());

            stmt.setObject(4, positionEntity.simulationId());
            stmt.setString(5, positionEntity.symbol());
            stmt.setInt(1, positionEntity.quantity());
            stmt.setBigDecimal(2, positionEntity.avgPrice());
            stmt.setTimestamp(3, updatedAt);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) throw new RuntimeException("Failed to update PositionEntity in database");
        }
        catch (Exception e)
        {
            throw new RuntimeException("Error updating PositionEntity", e);
        }
    }

    @Override
    public boolean delete(UUID simulationId, String symbol)
    {
        if (simulationId == null) throw new IllegalArgumentException("Simulation ID cannot be null");
        if (symbol == null) throw new IllegalArgumentException("Symbol cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)
        )
        {
            stmt.setObject(1, simulationId);
            stmt.setString(2, symbol);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected == 1;
        }
        catch (Exception e)
        {
            throw new RuntimeException("Error deleting PositionEntity", e);
        }
    }
}

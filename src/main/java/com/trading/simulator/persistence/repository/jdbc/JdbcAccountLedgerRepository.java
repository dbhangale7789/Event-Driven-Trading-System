// Implementation of the AccountLedgerRepository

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
import com.trading.simulator.persistence.entity.LedgerEntity;
import com.trading.simulator.persistence.enums.EventType;
import com.trading.simulator.persistence.mapper.RowMapper;
import com.trading.simulator.persistence.repository.AccountLedgerRepository;

public final class JdbcAccountLedgerRepository implements AccountLedgerRepository
{
    private final ConnectionProvider connectionProvider;
    private final RowMapper<LedgerEntity> rowMapper;
    private static final String INSERT_SQL = """
            INSERT INTO account_ledger (
                ledger_id,
                simulation_id,
                event_type,
                amount,
                balance,
                reference_id,
                updated_at
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
    private static final String SELECT_BY_ID_SQL = """
            SELECT * FROM account_ledger
            WHERE ledger_id = ?
        """;
    private static final String SELECT_BY_REFERENCE_ID_SQL = """
            SELECT * FROM account_ledger
            WHERE reference_id = ?
        """;
    private static final String SELECT_BY_SIMULATION_ID_SQL = """
            SELECT * FROM account_ledger
            WHERE simulation_id = ?
        """;
    private static final String SELECT_BY_EVENT_TYPE_SQL = """
            SELECT * FROM account_ledger
            WHERE simulation_id = ? AND event_type = ?
        """;

    public JdbcAccountLedgerRepository(
        ConnectionProvider connectionProvider,
        RowMapper<LedgerEntity> rowMapper
    )
    {
        this.connectionProvider = connectionProvider;
        this.rowMapper = rowMapper;
    }

    @Override
    public void save (LedgerEntity ledgerEntity)
    {
        if (ledgerEntity == null) throw new IllegalArgumentException("LedgerEntity cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(INSERT_SQL)
        )
        {
            Timestamp updatedAt = Timestamp.from(ledgerEntity.updatedAt());

            stmt.setObject(1, ledgerEntity.ledgerId());
            stmt.setObject(2, ledgerEntity.simulationId());
            stmt.setString(3, ledgerEntity.eventType().toString());
            stmt.setBigDecimal(4, ledgerEntity.amount());
            stmt.setBigDecimal(5, ledgerEntity.balance());
            stmt.setObject(6, ledgerEntity.referenceId());
            stmt.setTimestamp(7, updatedAt);

            int rows = stmt.executeUpdate();
            if (rows != 1) throw new RuntimeException("Failed to insert ledger entity");
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<LedgerEntity> findById(UUID ledgerId)
    {
        if (ledgerId == null) throw new IllegalArgumentException("Ledger ID cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL);
        )
        {
            stmt.setObject(1, ledgerId);

            try (ResultSet rs = stmt.executeQuery())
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
    public Optional<LedgerEntity> findByReferenceId(UUID referenceId)
    {
        if (referenceId == null) throw new IllegalArgumentException("Reference ID cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_REFERENCE_ID_SQL);
        )
        {
            stmt.setObject(1, referenceId);

            try (ResultSet rs = stmt.executeQuery())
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
    public List<LedgerEntity> findBySimulationId(UUID simulationId)
    {
        List<LedgerEntity> ledgers = new ArrayList<>();

        if (simulationId == null) throw new IllegalArgumentException("Simulation ID cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_SIMULATION_ID_SQL);
        )
        {
            stmt.setObject(1, simulationId);

            try(ResultSet rs = stmt.executeQuery())
            {
                while (rs.next()) ledgers.add(rowMapper.map(rs));
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }

        return ledgers;
    }

    @Override
    public List<LedgerEntity> findByEventType(UUID simulationId, EventType eventType)
    {
        List<LedgerEntity> ledgers = new ArrayList<>();

        if (simulationId == null) throw new IllegalArgumentException("Simulation ID cannot be null");
        if (eventType == null) throw new IllegalArgumentException("Event type cannot be null");

        try(
            Connection conn = connectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement(SELECT_BY_EVENT_TYPE_SQL);
        )
        {
            stmt.setObject(1, simulationId);
            stmt.setString(2, eventType.toString());

            try(ResultSet rs = stmt.executeQuery())
            {
                while (rs.next()) ledgers.add(rowMapper.map(rs));
            }
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }

        return ledgers;
    }
}

// Testing implementation of JdbcAccountLedgerRepository

package com.trading.simulator.testing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;

import com.trading.simulator.persistence.config.DatabaseConfig;
import com.trading.simulator.persistence.config.JdbcConnectionProvider;
import com.trading.simulator.persistence.entity.LedgerEntity;
import com.trading.simulator.persistence.enums.EventType;
import com.trading.simulator.persistence.mapper.LedgerRowMapper;
import com.trading.simulator.persistence.repository.jdbc.JdbcAccountLedgerRepository;

import io.github.cdimascio.dotenv.Dotenv;

public class JdbcAccountLedgerRepositoryTest
{
    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.load();

        DatabaseConfig databaseConfig = new DatabaseConfig(
            dotenv.get("DB_URL"),
            dotenv.get("DB_USERNAME"),
            dotenv.get("DB_PASSWORD"),
            Integer.parseInt(dotenv.get("DB_MAX_POOL_SIZE")),
            Integer.parseInt(dotenv.get("DB_MIN_IDLE"))
        );

        JdbcAccountLedgerRepository jdbcAccountLedgerRepository = new JdbcAccountLedgerRepository(
            new JdbcConnectionProvider(databaseConfig),
            new LedgerRowMapper()
        );

        LedgerEntity ledgerEntity = new LedgerEntity(
            UUID.randomUUID(),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            EventType.CREDIT,
            new BigDecimal(1655.326),
            new BigDecimal(12155.02),
            UUID.fromString("587117ac-b647-4c00-bca6-94f46177f9e9"),
            Instant.now()
        );

        LedgerEntity ledgerEntity2 = new LedgerEntity(
            UUID.randomUUID(),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            EventType.DEBIT,
            new BigDecimal(1522.3),
            new BigDecimal(596.02),
            UUID.fromString("df845611-6297-46a0-9d90-85a65327616c"),
            Instant.now()
        );

        LedgerEntity ledgerEntity3 = new LedgerEntity(
            UUID.randomUUID(),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            EventType.CREDIT,
            new BigDecimal(5796.326),
            new BigDecimal(2365.18),
            UUID.fromString("2bc5e216-1620-48c6-affa-75f817fc44cc"),
            Instant.now()
        );

        LedgerEntity ledgerEntity4 = new LedgerEntity(
            UUID.randomUUID(),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            EventType.CREDIT,
            new BigDecimal(1485.36),
            new BigDecimal(253.68),
            UUID.fromString("587117ac-b647-4c00-bca6-94f46177f9e9"),
            Instant.now()
        );

        LedgerEntity ledgerEntity5 = new LedgerEntity(
            UUID.randomUUID(),
            UUID.fromString("faf1e85e-46bc-492e-b920-c5b94658ee30"),
            EventType.CREDIT,
            new BigDecimal(258.36),
            new BigDecimal(125.02),
            UUID.fromString("2bc5e216-1620-48c6-affa-75f817fc44cc"),
            Instant.now()
        );

        LedgerEntity ledgerEntity6 = new LedgerEntity(
            UUID.randomUUID(),
            UUID.randomUUID(),
            EventType.CREDIT,
            new BigDecimal(258.36),
            new BigDecimal(125.02),
            UUID.fromString("258ac16b-3a63-4916-9244-d899ce97dbdd"),
            Instant.now()
        );

        // Test save method
        jdbcAccountLedgerRepository.save(ledgerEntity);
        jdbcAccountLedgerRepository.save(ledgerEntity2);
        jdbcAccountLedgerRepository.save(ledgerEntity3);
        jdbcAccountLedgerRepository.save(ledgerEntity4);
        jdbcAccountLedgerRepository.save(ledgerEntity5);

        try
        {
            jdbcAccountLedgerRepository.save(ledgerEntity6);
        }
        catch (Exception e)
        {
            System.out.println("Unable to save account ledger: " + ledgerEntity6);
            System.out.println();
            System.out.println();
        }

        // Test findById method
        System.out.println("Enter ledger id to find account ledger: ");

        Scanner sc = new Scanner(System.in);
        String ledgerId = sc.next();

        Optional<LedgerEntity> retrievedLedger = jdbcAccountLedgerRepository.findById(UUID.fromString(ledgerId));
        Optional<LedgerEntity> retrievedLedger2 = jdbcAccountLedgerRepository.findById(UUID.randomUUID());

        retrievedLedger.ifPresentOrElse(
            ledger -> System.out.println("Retrieved Ledger:" + ledger),
            () -> System.out.println("Ledger not found.")    
        );

        retrievedLedger2.ifPresentOrElse(
            ledger -> System.out.println("Retrieved Ledger:" + ledger),
            () -> System.out.println("Ledger not found.")    
        );

        // Test findByReferenceId method
        System.out.println("Enter trade id to find account ledger: ");

        String tradeId = sc.next();

        Optional<LedgerEntity> tradeLedger = jdbcAccountLedgerRepository.findByReferenceId(UUID.fromString(tradeId));

        System.out.println("Account ledger by trade id: " + tradeId);
        System.out.println(tradeLedger);
        System.out.println();
        System.out.println();

        // Test findBySimulationId method
        System.out.println("Enter simulation id to find orders: ");
        String simulationId = sc.next();

        List<LedgerEntity> allLedgerBySimulationId = jdbcAccountLedgerRepository.findBySimulationId(UUID.fromString(simulationId));

        System.out.println("All account ledger by simulation id: " + simulationId);
        System.out.println(allLedgerBySimulationId);
        System.out.println();
        System.out.println();

        // Test findByEventType method
        System.out.println("Enter simulation id to find orders: ");
        String simulationIdAndEventType = sc.next();

        System.out.println("Enter event type to find account ledger: ");
        String eventType = sc.next();

        List<LedgerEntity> allLedgerByEventType = jdbcAccountLedgerRepository.findByEventType(
            UUID.fromString(simulationIdAndEventType),
            EventType.valueOf(eventType)
        );

        System.out.println("All account ledger by simulation id: " + simulationIdAndEventType +
            " and event type: " + eventType
        );
        System.out.println(allLedgerByEventType);
        System.out.println();
        System.out.println();

        sc.close();
    }
}

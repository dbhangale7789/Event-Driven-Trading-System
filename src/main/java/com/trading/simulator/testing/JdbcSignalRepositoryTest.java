// Testing JDBC implementation of JdbcSignalRepository

package com.trading.simulator.testing;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.config.DatabaseConfig;
import com.trading.simulator.persistence.config.JdbcConnectionProvider;
import com.trading.simulator.persistence.entity.SignalEntity;
import com.trading.simulator.persistence.enums.SignalType;
import com.trading.simulator.persistence.mapper.SignalRowMapper;
import com.trading.simulator.persistence.repository.jdbc.JdbcSignalRepository;

import io.github.cdimascio.dotenv.Dotenv;

public class JdbcSignalRepositoryTest
{
    public static void main(String[] args) throws InterruptedException{
        Dotenv dotenv = Dotenv.load();

        DatabaseConfig databaseConfig = new DatabaseConfig(
            dotenv.get("DB_URL"),
            dotenv.get("DB_USERNAME"),
            dotenv.get("DB_PASSWORD"),
            Integer.parseInt(dotenv.get("DB_MAX_POOL_SIZE")),
            Integer.parseInt(dotenv.get("DB_MIN_IDLE"))
        );

        JdbcSignalRepository jdbcSignalRepository = new JdbcSignalRepository(
            new JdbcConnectionProvider(databaseConfig),
            new SignalRowMapper()
        );

        SignalEntity signalEntity = new SignalEntity(
            UUID.randomUUID(),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            UUID.fromString("b19abd21-9b9e-4010-83ed-cb1a781fe1de"),
            "TEL",
            SignalType.BUY,
            Instant.now()
        );

        SignalEntity signalEntity2 = new SignalEntity(
            UUID.randomUUID(),
            UUID.fromString("6272bfc0-5d28-4bb9-966c-cc685db4456f"),
            UUID.fromString("b19abd21-9b9e-4010-83ed-cb1a781fe1de"),
            "TEL",
            SignalType.BUY,
            Instant.now()
        );

        SignalEntity signalEntity3 = new SignalEntity(
            UUID.randomUUID(),
            UUID.fromString("6272bfc0-5d28-4bb9-966c-cc685db4456f"),
            UUID.fromString("b0179bc2-9615-4712-8b6d-2dc653ccf744"),
            "TEL",
            SignalType.BUY,
            Instant.now()
        );

        // // Test save method
        jdbcSignalRepository.save(signalEntity);
        jdbcSignalRepository.save(signalEntity2);
        jdbcSignalRepository.save(signalEntity3);

        // Test findById method
        Optional<SignalEntity> retrievedSignals = jdbcSignalRepository.findById(UUID.fromString("2745817f-4c3f-43a4-9b56-a69a65adb4b1"));
        Optional<SignalEntity> retrievedSignals2 = jdbcSignalRepository.findById(UUID.randomUUID());

        retrievedSignals.ifPresentOrElse(
            strt -> System.out.println("Retrieved Signal: " + retrievedSignals),
            () -> System.out.println("Signal not found.")
        );

        retrievedSignals2.ifPresentOrElse(
            strt -> System.out.println("Retrieved Signal: " + retrievedSignals2),
            () -> System.out.println("Signal not found.")
        );

        // Test findBySimulationId method
        List<SignalEntity> allSignalsBySimulationId = jdbcSignalRepository.findBySimulationId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        System.out.println("All siganls by simulation id (11111111-1111-1111-1111-111111111111): " + allSignalsBySimulationId);

        // Test findBySimulationId method
        List<SignalEntity> allSignalsByStrategynId = jdbcSignalRepository.findByStrategyId(UUID.fromString("b0179bc2-9615-4712-8b6d-2dc653ccf744"));
        System.out.println("All siganls by strategy id (b0179bc2-9615-4712-8b6d-2dc653ccf744): " + allSignalsByStrategynId);

        // Test findBySimulationId method
        List<SignalEntity> allSignalsBySymbolId = jdbcSignalRepository.findBySymbol(
            UUID.fromString("6272bfc0-5d28-4bb9-966c-cc685db4456f"),
            "TEL"
        );
        System.out.println("All siganls by symbol (TEL): " + allSignalsBySymbolId);
    }
}

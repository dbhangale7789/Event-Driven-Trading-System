// Testing implementation of JdbcPositionRepository

package com.trading.simulator.testing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;

import com.trading.simulator.persistence.config.DatabaseConfig;
import com.trading.simulator.persistence.config.JdbcConnectionProvider;
import com.trading.simulator.persistence.entity.PositionEntity;
import com.trading.simulator.persistence.mapper.PositionRowMapper;
import com.trading.simulator.persistence.repository.jdbc.JdbcPositionRepository;

import io.github.cdimascio.dotenv.Dotenv;

public class JdbcPositionRepositoryTest
{
    public static void main(String[] args) throws InterruptedException {
        Dotenv dotenv = Dotenv.load();

        DatabaseConfig databaseConfig = new DatabaseConfig(
            dotenv.get("DB_URL"),
            dotenv.get("DB_USERNAME"),
            dotenv.get("DB_PASSWORD"),
            Integer.parseInt(dotenv.get("DB_MAX_POOL_SIZE")),
            Integer.parseInt(dotenv.get("DB_MIN_IDLE"))
        );

        JdbcPositionRepository jdbcPositionRepository = new JdbcPositionRepository(
            new JdbcConnectionProvider(databaseConfig),
            new PositionRowMapper()
        );

        PositionEntity positionEntity = new PositionEntity(
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            "TEL",
            5,
            new BigDecimal(125.36),
            Instant.now()
        );

        // Test save method
        jdbcPositionRepository.save(positionEntity);

        // Test findBySimulationIdAndSymbol method
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter simulation id to find position: ");
        String simulationIdAndSymbol = sc.next();

        System.out.println("Enter symbol to find position: ");
        String symbol = sc.next();

        Optional<PositionEntity> retrievedPosition = jdbcPositionRepository.findBySimulationIdAndSymbol(UUID.fromString(simulationIdAndSymbol), symbol);

        retrievedPosition.ifPresentOrElse(
            pos -> System.out.println("Retrieved Position: " + retrievedPosition),
            () -> System.out.println("Position not found")
        );

        // Test findBySimulationId method
        System.out.println("Enter simulation id to find position: ");
        String simulationId = sc.next();

        List<PositionEntity> allBySimulationId = jdbcPositionRepository.findBySimulationId(UUID.fromString(simulationId));

        System.out.println("All positions by simulation id: " + simulationId);
        System.out.println(allBySimulationId);
        System.out.println();
        System.out.println();

        // Test update method
        System.out.println("Update sleep for 10 sec");
        Thread.sleep(10000);
        PositionEntity updatedPosition = new PositionEntity(
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            "TEL",
            100,
            new BigDecimal(250.50),
            Instant.now()
        );
        jdbcPositionRepository.update(updatedPosition);
        System.out.println("Position updated.");
        System.out.println();
        System.out.println();

        // Test delete method
        Thread.sleep(10000);
        System.out.println("Enter simulation id to delete position: ");
        String deleteSimulationId = sc.next();

        System.out.println("Enter symbol to delete position: ");
        String deleteSymbol = sc.next();

        jdbcPositionRepository.delete(UUID.fromString(deleteSimulationId), deleteSymbol);
        System.out.println("Position deleted.");
        System.out.println();
        System.out.println();

        sc.close();
    }
}

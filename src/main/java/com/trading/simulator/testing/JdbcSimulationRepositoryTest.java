// Testing JDBC implementation of SimulationRepository

package com.trading.simulator.testing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.config.DatabaseConfig;
import com.trading.simulator.persistence.config.JdbcConnectionProvider;
import com.trading.simulator.persistence.entity.SimulationEntity;
import com.trading.simulator.persistence.enums.SimulationStatus;
import com.trading.simulator.persistence.mapper.SimulationRowMapper;
import com.trading.simulator.persistence.repository.jdbc.JdbcSimulationRepository;

import io.github.cdimascio.dotenv.Dotenv;

public class JdbcSimulationRepositoryTest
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

        JdbcSimulationRepository jdbcSimulationRepository = new JdbcSimulationRepository(
            new JdbcConnectionProvider(databaseConfig),
            new SimulationRowMapper()
        );

        SimulationEntity simulationEntity = new SimulationEntity(
            UUID.randomUUID(),
            Instant.now(),
            null,
            new BigDecimal("59000.00"),
            SimulationStatus.RUNNING
        );

        // Test save method
        jdbcSimulationRepository.save(simulationEntity);

        // Test findById method with a random UUID that does not exist
        // Optional<SimulationEntity> retrievedSimulation = jdbcSimulationRepository.findById(simulationEntity.simulationId());
        Optional<SimulationEntity> retrievedSimulation = jdbcSimulationRepository.findById(UUID.randomUUID()); // Testing with a random UUID that does not exist
        
        retrievedSimulation.ifPresentOrElse(
            sim -> System.out.println("Retrieved Simulation: " + sim),
            () -> System.out.println("Simulation not found.")
        );

        // Test findAll method
        List<SimulationEntity> allSimulations = jdbcSimulationRepository.findAll();
        System.out.println("All Simulations: " + allSimulations);

        // Test update method
        SimulationEntity updatedSimulation = new SimulationEntity(
            simulationEntity.simulationId(),
            simulationEntity.startTime(),
            Instant.now(), // Set end time to now
            new BigDecimal("87000.00"), // Update initial capital
            SimulationStatus.COMPLETED // Update status to COMPLETED
        );
        Thread.sleep(10000); // Sleep for 1 second to ensure the end time is different
        jdbcSimulationRepository.update(updatedSimulation);

        // Test findById method
        SimulationEntity simulation =
        jdbcSimulationRepository
            .findById(simulationEntity.simulationId())
            .orElseThrow();
        System.out.println(simulation);

        // Test delete method
        boolean isDeleted = jdbcSimulationRepository.delete(UUID.fromString("9d1c7a8b-1301-42cb-ac8a-24eb13e8fe9b"));
        System.out.println("Simulation deleted: " + isDeleted);
    }
}

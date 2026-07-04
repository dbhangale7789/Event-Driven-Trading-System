// Testing JDBC implementation of JdbcStrategyRepository

package com.trading.simulator.testing;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.config.DatabaseConfig;
import com.trading.simulator.persistence.config.JdbcConnectionProvider;
import com.trading.simulator.persistence.entity.StrategyEntity;
import com.trading.simulator.persistence.mapper.StrategyRowMapper;
import com.trading.simulator.persistence.repository.jdbc.JdbcStrategyRepository;

import io.github.cdimascio.dotenv.Dotenv;

public class JdbcStrategyRepositoryTest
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

        JdbcStrategyRepository jdbcStrategyRepository = new JdbcStrategyRepository(
            new JdbcConnectionProvider(databaseConfig),
            new StrategyRowMapper()
        );

        StrategyEntity strategyEntity = new StrategyEntity(
            UUID.randomUUID(),
            UUID.fromString("50107f48-494f-4704-b676-e852a218b6b6"),
            "Testing strategy E"
        );

        // Test save method
        jdbcStrategyRepository.save(strategyEntity);

        // Test findById method
        Optional<StrategyEntity> retrievedStrategy = jdbcStrategyRepository.findById(UUID.fromString("b19abd21-9b9e-4010-83ed-cb1a781fe1de"));
        Optional<StrategyEntity> retrievedStrategy2 = jdbcStrategyRepository.findById(UUID.randomUUID());

        retrievedStrategy.ifPresentOrElse(
            strt -> System.out.println("Retrieved Strategy: " + retrievedStrategy),
            () -> System.out.println("Strategy not found.")
        );

        retrievedStrategy2.ifPresentOrElse(
            strt -> System.out.println("Retrieved Strategy: " + retrievedStrategy),
            () -> System.out.println("Strategy not found.")
        );

        // Test findBySimulationId method
        List<StrategyEntity> allSimulationStrategies = jdbcStrategyRepository.findBySimulationId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        System.out.println("All simulation strategies: " + allSimulationStrategies);

        // Test update method
        Thread.sleep(7000);
        System.out.println("Update sleep");
        StrategyEntity strategyEntityUpdate = new StrategyEntity(
            UUID.fromString("c423a4ec-5a74-4bda-8412-980197b4dc22"),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            "Testing strategy A to a"
        );
        jdbcStrategyRepository.update(strategyEntityUpdate);

        // Test delete method
        Thread.sleep(7000);
        System.out.println("delete sleep");
        if (jdbcStrategyRepository.delete(UUID.fromString("7c493410-2d19-4db1-aa5e-3c3ba65a1bc7"))) System.out.println("Strategy C delted");
        else System.out.println("Deletion failed");
    }
}

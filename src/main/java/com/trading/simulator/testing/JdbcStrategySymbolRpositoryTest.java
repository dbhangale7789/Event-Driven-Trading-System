// Testing JDBC implementation of JdbcStrategySymbolRpository

package com.trading.simulator.testing;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.trading.simulator.persistence.config.DatabaseConfig;
import com.trading.simulator.persistence.config.JdbcConnectionProvider;
import com.trading.simulator.persistence.entity.StrategySymbolEntity;
import com.trading.simulator.persistence.mapper.StrategySymbolRowMapper;
import com.trading.simulator.persistence.repository.jdbc.JdbcStrategySymbolRpository;

import io.github.cdimascio.dotenv.Dotenv;

public class JdbcStrategySymbolRpositoryTest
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

        JdbcStrategySymbolRpository jdbcStrategySymbolRpository = new JdbcStrategySymbolRpository(
            new JdbcConnectionProvider(databaseConfig),
            new StrategySymbolRowMapper()
        );


        StrategySymbolEntity strategySymbolEntity = new StrategySymbolEntity(
            UUID.randomUUID(),
            "JSW"
        );

        StrategySymbolEntity strategySymbolEntity2 = new StrategySymbolEntity(
            UUID.fromString("a39277d9-39f6-413d-888f-5ada0cbc7b2f"),
            "JSW"
        );

        StrategySymbolEntity strategySymbolEntity3 = new StrategySymbolEntity(
            UUID.fromString("a39277d9-39f6-413d-888f-5ada0cbc7b2f"),
            "TEL"
        );

        StrategySymbolEntity strategySymbolEntity5 = new StrategySymbolEntity(
            UUID.fromString("b0179bc2-9615-4712-8b6d-2dc653ccf744"),
            "JSW"
        );

        StrategySymbolEntity strategySymbolEntity6 = new StrategySymbolEntity(
            UUID.fromString("b0179bc2-9615-4712-8b6d-2dc653ccf744"),
            "TEL"
        );

        // Test save method
        jdbcStrategySymbolRpository.save(strategySymbolEntity);
        jdbcStrategySymbolRpository.save(strategySymbolEntity2);
        jdbcStrategySymbolRpository.save(strategySymbolEntity3);
        jdbcStrategySymbolRpository.save(strategySymbolEntity5);
        jdbcStrategySymbolRpository.save(strategySymbolEntity6);
        System.out.println("Saved successfully");

        // Test findByStrategyId method
        List<StrategySymbolEntity> strategySymbolEntitesByStrategyID = jdbcStrategySymbolRpository.findByStrategyId(
            UUID.fromString("a39277d9-39f6-413d-888f-5ada0cbc7b2f")
        );
        System.out.println("All symbols in a39277d9-39f6-413d-888f-5ada0cbc7b2f ID: " + strategySymbolEntitesByStrategyID);

        // Test findById method
        Optional<StrategySymbolEntity> strategySymbolById = jdbcStrategySymbolRpository.findById(
            UUID.fromString("a39277d9-39f6-413d-888f-5ada0cbc7b2f"),
            "JSW"
        );
        System.out.println("JSW in a39277d9-39f6-413d-888f-5ada0cbc7b2f ID: " + strategySymbolById);

        // Test delete method
        System.out.println("Delete sleep, check for b0179bc2-9615-4712-8b6d-2dc653ccf744, JSW");
        Thread.sleep(7000);
        if (jdbcStrategySymbolRpository.delete(UUID.fromString("b0179bc2-9615-4712-8b6d-2dc653ccf744"), "JSW")) System.out.println("Deleted JSW for b0179bc2-9615-4712-8b6d-2dc653ccf744");
        else System.out.println("Deletion failed");
        
        // Test deleteAllByStrategyID method
        System.out.println("Delete sleep, check for a39277d9-39f6-413d-888f-5ada0cbc7b2f");
        Thread.sleep(7000);
        if (jdbcStrategySymbolRpository.deleteAllByStrategyId(UUID.fromString("a39277d9-39f6-413d-888f-5ada0cbc7b2f"))) System.out.println("Deleted a39277d9-39f6-413d-888f-5ada0cbc7b2f");
        else System.out.println("Deletion failed");
    }
}

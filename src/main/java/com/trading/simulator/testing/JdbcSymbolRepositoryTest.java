// Testing JDBC implementation of SymbolRepository

package com.trading.simulator.testing;

import java.util.List;
import java.util.Optional;

import com.trading.simulator.persistence.config.DatabaseConfig;
import com.trading.simulator.persistence.config.JdbcConnectionProvider;
import com.trading.simulator.persistence.entity.SymbolEntity;
import com.trading.simulator.persistence.mapper.SymbolRowMapper;
import com.trading.simulator.persistence.repository.jdbc.JdbcSymbolRepository;

import io.github.cdimascio.dotenv.Dotenv;

public class JdbcSymbolRepositoryTest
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

        JdbcSymbolRepository jdbcSymbolRepository = new JdbcSymbolRepository(
            new JdbcConnectionProvider(databaseConfig),
            new SymbolRowMapper()
        );

        SymbolEntity symbolEntity = new SymbolEntity(
            "JSW",
            "Jindal Steel limited",
            5
        );

        // SymbolEntity symbolEntity = new SymbolEntity(
        //     "RELS",
        //     "Reliance Industries Limited",
        //     5
        // );

        // Test save method
        jdbcSymbolRepository.save(symbolEntity);

        // Test findBySymbol method
        Optional<SymbolEntity> retrievedSymbol = jdbcSymbolRepository.findBySymbol("RELS");

        retrievedSymbol.ifPresentOrElse(
            symbol -> System.out.println("Retrieved Symbol: " + symbol),
            () -> System.out.println("Symbol not found.")
        );
        Thread.sleep(5000);

        // Test findAll method
        List<SymbolEntity> allSymbols = jdbcSymbolRepository.findAll();
        System.out.println("All symbols: " + allSymbols);

        // Test update method
        SymbolEntity updateSymbolEntity = new SymbolEntity(
            "RELS",
            "Reliance Ambani Updated",
            100
        );
        Thread.sleep(5000);
        jdbcSymbolRepository.update(updateSymbolEntity);

        // Test delete method
        Thread.sleep(5000);
        jdbcSymbolRepository.delete("RELS");
    }
}

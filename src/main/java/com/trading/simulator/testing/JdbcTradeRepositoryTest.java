// Testing implementation of JdbcTradeRepositoryTest

package com.trading.simulator.testing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;

import com.trading.simulator.persistence.config.DatabaseConfig;
import com.trading.simulator.persistence.config.JdbcConnectionProvider;
import com.trading.simulator.persistence.entity.TradeEntity;
import com.trading.simulator.persistence.enums.TradeSide;
import com.trading.simulator.persistence.mapper.TradeRowMapper;
import com.trading.simulator.persistence.repository.jdbc.JdbcTradeRepository;

import io.github.cdimascio.dotenv.Dotenv;

public class JdbcTradeRepositoryTest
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

        JdbcTradeRepository jdbcTradeRepository = new JdbcTradeRepository(
            new JdbcConnectionProvider(databaseConfig),
            new TradeRowMapper()
        );

        TradeEntity tradeEntity = new TradeEntity(
            UUID.randomUUID(),
            UUID.fromString("91c392cc-5f98-4754-9412-2f1de6b95c93"),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            "TEL",
            TradeSide.BUY,
            new BigDecimal("25.25"),
            52,
            Instant.now()
        );

        TradeEntity tradeEntity2 = new TradeEntity(
            UUID.randomUUID(),
            UUID.fromString("d5780d6b-6610-47a2-a362-87162b761cc1"),
            UUID.fromString("faf1e85e-46bc-492e-b920-c5b94658ee30"),
            "TEL",
            TradeSide.SELL,
            new BigDecimal("28.5"),
            2,
            Instant.now()
        );

        TradeEntity tradeEntity3 = new TradeEntity(
            UUID.randomUUID(),
            UUID.fromString("bad30d23-71bc-46ce-bba3-b4e151444c52"),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            "TEL",
            TradeSide.SELL,
            new BigDecimal("29.34"),
            7,
            Instant.now()
        );

        TradeEntity tradeEntity4 = new TradeEntity(
            UUID.randomUUID(),
            UUID.fromString("f8bc53e3-c36b-4984-bf42-922f338e3dcb"),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            "TEL",
            TradeSide.SELL,
            new BigDecimal("36.21"),
            17,
            Instant.now()
        );

        TradeEntity tradeEntity5 = new TradeEntity(
            UUID.randomUUID(),
            UUID.fromString("91c392cc-5f98-4754-9412-2f1de6b95c93"),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            "TEL",
            TradeSide.BUY,
            new BigDecimal("25.25"),
            52,
            Instant.now()
        );

        // Test save method
        jdbcTradeRepository.save(tradeEntity);
        jdbcTradeRepository.save(tradeEntity2);
        jdbcTradeRepository.save(tradeEntity3);
        jdbcTradeRepository.save(tradeEntity4);
        jdbcTradeRepository.save(tradeEntity5);


        // Test findById method
        System.out.println("Enter trade id to find trade: ");

        Scanner sc = new Scanner(System.in);
        String tradeId = sc.next();

        Optional<TradeEntity> retrievedTrade = jdbcTradeRepository.findById(UUID.fromString(tradeId));
        Optional<TradeEntity> retrievedTrade2 = jdbcTradeRepository.findById(UUID.randomUUID());

        retrievedTrade.ifPresentOrElse(
            order -> System.out.println("Retrieved Order: " + retrievedTrade),
            () -> System.out.println("Order Not found.")
        );

        retrievedTrade2.ifPresentOrElse(
            order -> System.out.println("Retrieved Order: " + retrievedTrade2),
            () -> System.out.println("Order Not found.")
        );
        System.out.println();
        System.out.println();



        // Test findByOrderId method
        System.out.println("Enter order id to find trade: ");
        String orderId = sc.next();

        List<TradeEntity> allTradeByOrderId = jdbcTradeRepository.findByOrderId(UUID.fromString(orderId));

        System.out.println("All trade by order id: " + orderId);
        System.out.println(allTradeByOrderId);
        System.out.println();
        System.out.println();




        // Test findBySimulationId method
        System.out.println("Enter simulation id to find trade: ");
        String simulationId = sc.next();

        List<TradeEntity> allTradeBySimulationId = jdbcTradeRepository.findBySimulationId(UUID.fromString(simulationId));

        System.out.println("All trade by simulation id: " + simulationId);
        System.out.println(allTradeBySimulationId);
        System.out.println();
        System.out.println();




        // Test findBySymbol method
        System.out.println("Enter simulation id to find trade: ");
        String simulationIdAndSymbol = sc.next();

        System.out.println("Enter symbol to find trade: ");
        String symbol = sc.next();

        List<TradeEntity> allTradeBySymbol = jdbcTradeRepository.findBySymbol(UUID.fromString(simulationIdAndSymbol), symbol);

        System.out.println(
            "All trade by simulation id: " + simulationIdAndSymbol +
            " and symbol: " + symbol
        );
        System.out.println(allTradeBySymbol);
        System.out.println();
        System.out.println();


        
        // Test findBySide method
        System.out.println("Enter simulation id to find trade: ");
        String simulationIdAndSide = sc.next();

        System.out.println("Enter side to find trade: ");
        String side = sc.next();

        List<TradeEntity> allTradeBySide = jdbcTradeRepository.findBySide(UUID.fromString(simulationIdAndSide), TradeSide.valueOf(side));

        System.out.println(
            "All trade by simulation id: " + simulationIdAndSide +
            " and side: " + side
        );
        System.out.println(allTradeBySide);
        System.out.println();
        System.out.println();

        

        // Test findBySymbolAndSide method
        System.out.println("Enter simulation id to find trade: ");
        String simulationIdAndSymbolAndSide = sc.next();

        System.out.println("Enter symbol to find trade: ");
        String symbolAndSide = sc.next();

        System.out.println("Enter side to find trade: ");
        String sideAndSymbol = sc.next();

        List<TradeEntity> allTradeBySymbolAndSide = 
            jdbcTradeRepository.findBySymbolAndSide(UUID.fromString(simulationIdAndSymbolAndSide), symbolAndSide, TradeSide.valueOf(sideAndSymbol));

        System.out.println(
            "All trade by simulation id: " + simulationIdAndSymbolAndSide +
            " and symbol: " + symbolAndSide +
            " and side: " + sideAndSymbol
        );
        System.out.println(allTradeBySymbolAndSide);
        System.out.println();
        System.out.println();



        // Test findByExecutedBetween method
        System.out.println("Enter simulation id to find trade: ");
        String simulationIdAndTime = sc.next();

        Instant from = Instant.parse("2026-02-14T15:30:00Z");
        Instant to = Instant.parse("2026-02-14T15:30:00Z");

        List<TradeEntity> allTradeByTime = jdbcTradeRepository.findByExecutedBetween(UUID.fromString(simulationIdAndTime), from, to);

        System.out.println(
            "All trade by simulation id: " + simulationIdAndTime +
            " and from: " + from +
            " and to: " + to
        );
        System.out.println(allTradeByTime);
        System.out.println();
        System.out.println();


        sc.close();
    }
}

// Testing implementation of JdbcOrderRepository

package com.trading.simulator.testing;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;

import com.trading.simulator.persistence.config.DatabaseConfig;
import com.trading.simulator.persistence.config.JdbcConnectionProvider;
import com.trading.simulator.persistence.entity.OrderEntity;
import com.trading.simulator.persistence.enums.OrderSide;
import com.trading.simulator.persistence.enums.OrderStatus;
import com.trading.simulator.persistence.mapper.OrderRowMapper;
import com.trading.simulator.persistence.repository.jdbc.JdbcOrderRepository;

import io.github.cdimascio.dotenv.Dotenv;

public class JdbcOrderRepositoryTest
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

        JdbcOrderRepository jdbcOrderRepository = new JdbcOrderRepository(
            new JdbcConnectionProvider(databaseConfig),
            new OrderRowMapper()  
        );

        OrderEntity orderEntity = new OrderEntity(
            UUID.randomUUID(),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            UUID.randomUUID(),
            "TEL",
            OrderSide.BUY,
            5,
            OrderStatus.PLACED,
            Instant.now()
        );

        OrderEntity orderEntity2 = new OrderEntity(
            UUID.randomUUID(),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            UUID.randomUUID(),
            "TEL",
            OrderSide.SELL,
            19,
            OrderStatus.EXECUTED,
            Instant.now()
        );

        OrderEntity orderEntity3 = new OrderEntity(
            UUID.randomUUID(),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            UUID.randomUUID(),
            "TEL",
            OrderSide.BUY,
            74,
            OrderStatus.PLACED,
            Instant.now()
        );

        OrderEntity orderEntity4 = new OrderEntity(
            UUID.randomUUID(),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            UUID.randomUUID(),
            "TEL",
            OrderSide.BUY,
            26,
            OrderStatus.REJECTED,
            Instant.now()
        );

        OrderEntity orderEntity5 = new OrderEntity(
            UUID.randomUUID(),
            UUID.fromString("faf1e85e-46bc-492e-b920-c5b94658ee30"),
            UUID.randomUUID(),
            "TEL",
            OrderSide.SELL,
            7,
            OrderStatus.EXECUTED,
            Instant.now()
        );

        OrderEntity orderEntity6 = new OrderEntity(
            UUID.randomUUID(),
            UUID.fromString("faf1e85e-46bc-492e-b920-c5b94658ee30"),
            UUID.randomUUID(),
            "TEL",
            OrderSide.SELL,
            7,
            OrderStatus.EXECUTED,
            Instant.now()
        );

        // Test save method
        jdbcOrderRepository.save(orderEntity);
        jdbcOrderRepository.save(orderEntity2);
        jdbcOrderRepository.save(orderEntity3);
        jdbcOrderRepository.save(orderEntity4);
        jdbcOrderRepository.save(orderEntity5);

        try
        {
            jdbcOrderRepository.save(orderEntity6);
        }
        catch (Exception e)
        {
            System.out.println("Unable to save Order: " + orderEntity6);
            System.out.println();
        }

        // Test findById method
        System.out.println("Enter Order id to find order: ");

        Scanner sc = new Scanner(System.in);
        String orderId = sc.next();

        Optional<OrderEntity> retrievedOrder = jdbcOrderRepository.findById(UUID.fromString(orderId));
        Optional<OrderEntity> retrievedOrder2 = jdbcOrderRepository.findById(UUID.randomUUID());

        retrievedOrder.ifPresentOrElse(
            order -> System.out.println("Retrieved Order: " + order),
            () -> System.out.println("Order Not found.")
        );

        retrievedOrder2.ifPresentOrElse(
            order -> System.out.println("Retrieved Order: " + order),
            () -> System.out.println("Order Not found.")
        );
        System.out.println();

        // Test findBySimulationId method
        System.out.println("Enter simulation id to find orders: ");
        String simulationId = sc.next();

        List<OrderEntity> allOrderBySimulationId = jdbcOrderRepository.findBySimulationId(UUID.fromString(simulationId));

        System.out.println("All orders by simulation id: " + simulationId);
        System.out.println(allOrderBySimulationId);
        System.out.println();
        System.out.println();

        // Test findByClientOrderId method
        System.out.println("Enter Client Order id to find order: ");
        String clientOrderId = sc.next();

        Optional<OrderEntity> clientOrder = jdbcOrderRepository.findByClientOrderId(UUID.fromString(clientOrderId));

        clientOrder.ifPresentOrElse(
            order -> System.out.println("Client Order: " + clientOrder),
            () -> System.out.println("Client order Not found.")
        );
        System.out.println();
        System.out.println();

        // Test findBySymbol method
        System.out.println("Enter simulation id to find orders: ");
        String simulationIdSymbol = sc.next();

        System.out.println("Enter symbol to find orders: ");
        String symbol = sc.next();

        List<OrderEntity> allOrderBySymbol = jdbcOrderRepository.findBySymbol(
            UUID.fromString(simulationIdSymbol),
            symbol
        );

        System.out.println("All orders by simulation id: " + simulationIdSymbol + " and symbol: " + symbol);
        System.out.println(allOrderBySymbol);
        System.out.println();
        System.out.println();

        // Test findByStatus method
        System.out.println("Enter simulation id to find orders: ");
        String simulationIdStatus = sc.next();

        System.out.println("Enter status (PLACED, EXECUTED, REJECTED) to find orders: ");
        OrderStatus orderStatus = OrderStatus.valueOf(sc.next());

        List<OrderEntity> allOrderByStatus = jdbcOrderRepository.findByStatus(
            UUID.fromString(simulationIdStatus),
            orderStatus
        );

        System.out.println("All orders by simulation id: " + simulationIdStatus + " and status: " + orderStatus);
        System.out.println(allOrderByStatus);
        System.out.println();
        System.out.println();

        // Test findBySymbolAndStatus method
        System.out.println("Enter simulation id to find orders: ");
        String simulationIdSymbolAndStatus = sc.next();

        System.out.println("Enter symbol to find orders: ");
        String symbolAndStatus = sc.next();

        System.out.println("Enter status (PLACED, EXECUTED, REJECTED) to find orders: ");
        OrderStatus orderStatusAndSymbol = OrderStatus.valueOf(sc.next());

        List<OrderEntity> allOrderBySymbolAndStatus = jdbcOrderRepository.findBySymbolAndStatus(
            UUID.fromString("simulationIdSymbolAndStatus"),
            symbolAndStatus,
            orderStatusAndSymbol
        );

        System.out.println(
            "All orders by simulation id: " + simulationIdSymbolAndStatus +
            " and symbol: " + symbolAndStatus +
            " and status: " + orderStatusAndSymbol
        );
        System.out.println(allOrderBySymbolAndStatus);
        System.out.println();
        System.out.println();

        sc.close();

        // Test update method
        Thread.sleep(7000);
        System.out.println("Update sleep");
        OrderEntity orderEntityUpdate = new OrderEntity(
            UUID.fromString("1dd6178c-16c2-40b6-8062-a00baabc65d4"),
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            UUID.fromString("f529a644-5b46-4291-b608-66460a50a2af"),
            "TEL",
            OrderSide.SELL,
            99,
            OrderStatus.EXECUTED,
            Instant.now()
        );
        jdbcOrderRepository.update(orderEntityUpdate);
    }
}

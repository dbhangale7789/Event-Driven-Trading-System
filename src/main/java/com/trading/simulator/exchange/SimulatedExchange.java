// Simulated-Exchange

package com.trading.simulator.exchange;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.trading.simulator.market.PriceSource;
import com.trading.simulator.events.ExchangeConfig;

public final class SimulatedExchange implements Exchange
{
    private final ExchangeConfig exchangeConfig;
    private final PriceSource priceSource;
    private final Clock clock;
    private final Random rng = new Random();

    private long exchangeOrderCounter = 0;

    public SimulatedExchange(ExchangeConfig exchangeConfig, PriceSource priceSource, Clock clock)
    {
        this.exchangeConfig = exchangeConfig;
        this.priceSource = priceSource;
        this.clock = clock;
    }


    @Override
    public List<ExchangeEvent> submit(OrderIntent orderIntent)
    {
        if (orderIntent.quantity() <= 0)
        {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        String exchangeOrderID = "EXCH-" + (++exchangeOrderCounter);
        Instant timestamp = clock.instant();

        // 1. rejection path
        if (rng.nextDouble() < exchangeConfig.rejectionProbability())
        {
            return List.of(new OrderRejected(
                exchangeOrderID,
                orderIntent.clientOrderID(),
                "Simulated-Rejection",
                timestamp
            ));
        }

        return generateFills(orderIntent, exchangeOrderID);
    }

    private List<ExchangeEvent> generateFills(OrderIntent orderIntent, String exchangeOrderID)
    {
        List<ExchangeEvent> events = new ArrayList<>();

        int remaining = orderIntent.quantity();

        while (remaining > 0)
        {
            int chunk = Math.min(remaining, randomChunkSize(orderIntent.quantity()));
            remaining -= chunk;

            double price = priceSource.getCurrentPrice(orderIntent.symbol());
            Instant timestamp = clock.instant();

            events.add(new Fill(
                exchangeOrderID,
                orderIntent.clientOrderID(),
                orderIntent.symbol(),
                orderIntent.side(),
                chunk,
                price,
                timestamp
            ));
        }
        
        return events;
    }

    private int randomChunkSize(int maxQty)
    {
        return 1 + rng.nextInt(maxQty);
    }
}

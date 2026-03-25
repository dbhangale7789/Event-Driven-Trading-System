// Execution-Engine
//     Take Trade-Action. Emit Fills. 

package com.trading.simulator.execution;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.trading.simulator.pnl.FillListener;
import com.trading.simulator.events.TradeAction;
import com.trading.simulator.exchange.Exchange;
import com.trading.simulator.exchange.ExchangeEvent;
import com.trading.simulator.exchange.Fill;
import com.trading.simulator.exchange.OrderIntent;
import com.trading.simulator.exchange.OrderRejected;

public final class DefaultExecutionEngine implements ExecutionEngine
{
    private final Exchange exchange;
    private final Clock clock;
    private final Duration maxExecutionDuration;

    private List<FillListener> fillListeners;

    private Map<UUID, ExecutionContext> activeExecution;

    // testing variable
    private int rejectedCount = 0;

    public DefaultExecutionEngine(Exchange exchange, Duration maxExecutionDuration, Clock clock)
    {
        this.exchange = exchange;
        this.clock = clock;
        this.maxExecutionDuration = maxExecutionDuration;

        fillListeners = new ArrayList<>();
        activeExecution = new ConcurrentHashMap<>();
    }

    @Override
    public void execute(TradeAction tradeAction)
    {
        Instant now = Instant.now(clock);

        OrderIntent orderIntent = new OrderIntent(
            UUID.randomUUID(),
            tradeAction.symbol(),
            tradeAction.side(),
            tradeAction.quantity(),
            now,
            maxExecutionDuration
        );

        // If already expired → drop silently
        // why not universal maxExecutionDuration, later can introduce per symbol expiry duration
        Instant expiry = orderIntent.timestamp().plus(orderIntent.maxExecutionDuration());

        if (now.isAfter(expiry)) return;

        ExecutionContext executionContext = new ExecutionContext(orderIntent, expiry);
        activeExecution.put(orderIntent.clientOrderID(), executionContext);

        List<ExchangeEvent> events = exchange.submit(orderIntent);

        for(ExchangeEvent event : events) handleExchangeEvent(event, executionContext);
    }

    private void handleExchangeEvent(ExchangeEvent event, ExecutionContext executionContext)
    {
        switch (event)
        {
            case Fill fill -> {
                executionContext.remainingQty -= fill.filledQty();
                if (fill.timestamp().isBefore(executionContext.expiry))
                {
                    emitFill(fill);
                }

                if (executionContext.remainingQty == 0) activeExecution.remove(executionContext.orderIntent.clientOrderID());
            }

            case OrderRejected orderRejected -> {
                activeExecution.remove(orderRejected.clientOrderID());
                // testing:
                System.out.println("Order Rejected: " + rejectedCount);
                rejectedCount++;
            }
        }
    }

    private static class ExecutionContext
    {
        final OrderIntent orderIntent;
        int remainingQty;
        final Instant expiry;

        ExecutionContext(OrderIntent orderIntent, Instant expiry)
        {
            this.orderIntent = orderIntent;
            this.remainingQty = orderIntent.quantity();
            this.expiry = expiry;
        }
    }

    private void emitFill(Fill fill)
    {
        for (FillListener listener : fillListeners)
        {
            listener.onFill(fill);
        }
    }

    public void registerFillListener(FillListener fillListener)
    {
        this.fillListeners.add(fillListener);
    }
}

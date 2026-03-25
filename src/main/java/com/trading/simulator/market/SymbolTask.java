//  SymbolTask: Implements "Runnable".
//      This wrapper class implement "Runnable" wrapper around "SymbolProcessEngine".
//      Each symbol has it's parent "marketEngine" object to return ticket.

package com.trading.simulator.market;

import java.util.function.Consumer;

import com.trading.simulator.events.SymbolConfig;
import com.trading.simulator.events.SymbolEvent;

public class SymbolTask implements Runnable
{
    private final SymbolProcessEngine symbolProcessEngine;
    private final Consumer<SymbolEvent> onSymbolTick;

    // tickRate/1000ms: how much time sleep after each tick.
    private final int sleepTime;

    public SymbolTask(SymbolConfig symbolConfig, Consumer<SymbolEvent> onTick, PriceSource marketPriceStore)
    {
        this.onSymbolTick = onTick;

        sleepTime = 1000 / symbolConfig.tickRate();

        symbolProcessEngine = new SymbolProcessEngine(symbolConfig.symbol(), symbolConfig.startPrice(),
            symbolConfig.volatility(), symbolConfig.drift(), symbolConfig.tickRate(), marketPriceStore);
    }

    @Override
    public void run()
    {
        try
        {
            while(!Thread.currentThread().isInterrupted())
            {
                SymbolEvent tick = symbolProcessEngine.generateTick();
                publish(tick);
                Thread.sleep(sleepTime);
            }
        } catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();     // restore interrupt by Thread.isInterrupted()
        }
    }

    private void publish(SymbolEvent tick)
    {
        onSymbolTick.accept(tick);
    }
}

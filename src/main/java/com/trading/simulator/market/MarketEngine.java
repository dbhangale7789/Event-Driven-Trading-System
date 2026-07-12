// Responsibilities:
//      Accept List of "SymbolConfig".
//      Generate and maintain N symbol's "SymbolTask".
//      It must concurrency friendly and scalable.
//      Handle upto 500 symbols and tickrate upto 100.
//          use fixedThreadPool
//      Market Engine: Emits facts -> “This is what the price is”.

package com.trading.simulator.market;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import com.trading.simulator.events.SymbolConfig;
import com.trading.simulator.events.SymbolEvent;
import com.trading.simulator.simulation.snapshot.SymbolSnapshot;

public class MarketEngine
{
    private final List<SymbolConfig> symbolConfigs;
    private final Consumer<SymbolEvent> onTick;
    private final PriceSource marketPriceStore;
    private final int noOfSymbols;

    private ExecutorService executorService;
    private Map<String, Future<?>> runningTasks;

    public MarketEngine(List<SymbolConfig> symbolConfigs, int noOfSymbols, Consumer<SymbolEvent> onTick, PriceSource marketPriceStore) {
        this.symbolConfigs = symbolConfigs;
        this.onTick = onTick;
        this.marketPriceStore = marketPriceStore;
        this.noOfSymbols = noOfSymbols;
        runningTasks = new ConcurrentHashMap<>();
    }

    public void start() {
        executorService = Executors.newFixedThreadPool(noOfSymbols);

        for(int i=0; i<noOfSymbols; i++)
        {
            Runnable runnable = new SymbolTask(symbolConfigs.get(i), onTick, marketPriceStore);
            Future<?> future = executorService.submit(runnable);
            runningTasks.put(symbolConfigs.get(i).symbol(), future);
        }
    }

    public void stop() {
        // 1. Interrupt all running tasks
        for (Future<?> future : runningTasks.values())
        {
            future.cancel(true);
        }

        // 2. Interrupt executor threads
        executorService.shutdownNow();

        try
        {
            // 3. wait for terminaation
            if (!executorService.awaitTermination(10, TimeUnit.SECONDS))
                System.err.println("Market-Engine did not terminate cleanly.");
        } catch (InterruptedException e)
        {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public List<SymbolSnapshot>  getSymbolSnapshots() {
        List<SymbolSnapshot> symbolSnapshots = new ArrayList<>();

        for (SymbolConfig symbolConfig: symbolConfigs)
        {
            String symbol = symbolConfig.symbol();
            double currPrice = marketPriceStore.getCurrentPrice(symbol);

            symbolSnapshots.add(new SymbolSnapshot(symbol, currPrice));
        }

        return symbolSnapshots;
    }
}

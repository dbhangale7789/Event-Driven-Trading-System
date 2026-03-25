// Runner class

package com.trading.simulator.bootstrap;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import com.trading.simulator.market.MarketEngine;

public class TradingSystem
{
    private final MarketEngine marketEngine;
    private ExecutorService strategyExecutor;

    public TradingSystem(MarketEngine marketEngine, ExecutorService strategyExecutor)
    {
        this.marketEngine = marketEngine;
        this.strategyExecutor = strategyExecutor;
    }

    public void start()
    {
        System.out.println("Starting Market-Engine.");
        marketEngine.start();
        System.out.println("Market-Engine started.");
    }

    public void stop()
    {
        try
        {
            // 1. Stop market engine
            marketEngine.stop();
            
            // 2. stop accepting new tasks
            strategyExecutor.shutdown();

            try
            {
                // 3. wait for queued tasks
                if (!strategyExecutor.awaitTermination(30, TimeUnit.SECONDS))
                    strategyExecutor.shutdownNow();
            } catch (InterruptedException e)
            {
                strategyExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        catch (Exception e)
        {
            System.err.println("Unable to stop system");
            e.printStackTrace();
        }
    }
}

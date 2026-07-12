package com.trading.simulator.simulation;

import com.trading.simulator.decision.TradeDecisionEngine;
import com.trading.simulator.events.SymbolConfig;
import com.trading.simulator.exchange.Exchange;
import com.trading.simulator.execution.ExecutionEngine;
import com.trading.simulator.market.MarketEngine;
import com.trading.simulator.market.PriceSource;
import com.trading.simulator.pnl.ExecutionLogger;
import com.trading.simulator.pnl.PnLEngine;
import com.trading.simulator.simulation.snapshot.PositionSnapshot;
import com.trading.simulator.simulation.snapshot.SimulationSnapshot;
import com.trading.simulator.simulation.snapshot.SymbolSnapshot;
import com.trading.simulator.strategy.StrategyEngine;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

public class TradingSimulation
{
    private final UUID simulationUUID;
    private final TradingSimulationConfig config;
    private SimulationStatus status;

    private final MarketEngine marketEngine;
    private final StrategyEngine strategyEngine;
    private final TradeDecisionEngine tradeDecisionEngine;
    private final ExecutionEngine executionEngine;
    private final Exchange exchange;
    private final ExecutionLogger executionLogger;
    private final PnLEngine pnLEngine;

    private final Clock clock;
    private final PriceSource priceSource;
    private final ExecutorService strategyExecutor;

    public TradingSimulation(
            UUID simulationUUID,
            TradingSimulationConfig config,
            SimulationStatus status,

            MarketEngine marketEngine,
            StrategyEngine strategyEngine,
            TradeDecisionEngine tradeDecisionEngine,
            ExecutionEngine executionEngine,
            Exchange exchange,
            ExecutionLogger executionLogger,
            PnLEngine pnLEngine,

            Clock clock,
            PriceSource priceSource,
            ExecutorService strategyExecutor
    ) {
        this.simulationUUID = simulationUUID;
        this.config = config;
        this.status = status;

        this.marketEngine = marketEngine;
        this.strategyEngine = strategyEngine;
        this.tradeDecisionEngine = tradeDecisionEngine;
        this.executionEngine = executionEngine;
        this.exchange = exchange;
        this.executionLogger = executionLogger;
        this.pnLEngine = pnLEngine;

        this.clock = clock;
        this.priceSource = priceSource;
        this.strategyExecutor = strategyExecutor;
    }

    public void start() {
        if (status == SimulationStatus.RUNNING) {return;}
        marketEngine.start();
        status = SimulationStatus.RUNNING;
    }

    public void stop() {
        if (status == SimulationStatus.STOPPED) {return;}

        try {
            // 1. Stop market engine
            marketEngine.stop();

            // 2. stop accepting new tasks
            strategyExecutor.shutdown();

            try {
                // 3. wait for queued tasks
                if (!strategyExecutor.awaitTermination(30, TimeUnit.SECONDS))
                    strategyExecutor.shutdownNow();
            }
            catch (InterruptedException e) {
                strategyExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
            status = SimulationStatus.STOPPED;
        }
        catch (Exception e) {
            System.err.println("Unable to stop simulation: " + this);
            e.printStackTrace();
        }
    }

    public TradingSimulationConfig getConfig() {
        return config;
    }

    public SimulationStatus getStatus() { return status; }

    public UUID getSimulationUUID() {
        return simulationUUID;
    }

    public PriceSource getPriceSource() {
        return priceSource;
    }

    public SimulationSnapshot getSnapshot() {
        return new SimulationSnapshot(
                this.getSimulationUUID(),
                this.getStatus(),
                pnLEngine.getPortfolioSnapshot(),
                pnLEngine.getPositionSnapshots(),
                marketEngine.getSymbolSnapshots()
        );
    }
}

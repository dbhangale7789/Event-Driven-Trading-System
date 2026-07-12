package com.trading.simulator.simulation;

import com.trading.simulator.decision.DefaultRiskManager;
import com.trading.simulator.decision.DefaultTradeDecisionEngine;
import com.trading.simulator.events.*;
import com.trading.simulator.exchange.Exchange;
import com.trading.simulator.exchange.SimulatedExchange;
import com.trading.simulator.execution.DefaultExecutionEngine;
import com.trading.simulator.market.MarketEngine;
import com.trading.simulator.market.MarketPriceStore;
import com.trading.simulator.market.PriceSource;
import com.trading.simulator.pnl.ExecutionLogger;
import com.trading.simulator.pnl.PnLEngine;
import com.trading.simulator.strategy.Strategy;
import com.trading.simulator.strategy.StrategyEngine;
import com.trading.simulator.strategy.ThresholdStrategy;
import com.trading.simulator.strategy.TrendStrategy;

import java.time.Clock;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class SimulationFactory
{
    private Map<String, ThresholdStrategyConfig> loadThresholdStrategyConfig(List<SymbolConfig> symbolConfigs) {
        Map<String, ThresholdStrategyConfig> mutable = new HashMap<>();

        ThresholdStrategyConfig thresholdStrategyConfig;
        double minThreshold;
        double maxThreshold;
        double A = 0.15;         // A controls sensitivity to noise
        double B = 2.0;          // B controls sensitivity to trend

        for (SymbolConfig sym : symbolConfigs)
        {
            // alpha = A × volatility + B × |drift|
            double alpha = (A * sym.volatility()) + (B * Math.abs(sym.drift()));

            // hysteresis factor
            double h = 0.3 * alpha;

            minThreshold = sym.startPrice() * (1 - alpha);
            maxThreshold = sym.startPrice() * (1 + alpha);

            thresholdStrategyConfig = new ThresholdStrategyConfig(minThreshold, maxThreshold, h, sym.symbol());

            mutable.put(sym.symbol(), thresholdStrategyConfig);
        }

        return Map.copyOf(mutable);
    }

    private Map<String, TrendStrategyConfig> loadTrendStrategyConfig(List<SymbolConfig> symbolConfigs) {
        Map<String, TrendStrategyConfig> mutable = new HashMap<>();

        TrendStrategyConfig trendStrategyConfig;
        // persistenceCapMs: Strong trend = ~2 seconds of persistence
        // stale gap: rule of thumb, staleGapMs = 2 × persistenceCapMs;

        for (SymbolConfig sym : symbolConfigs)
        {
            trendStrategyConfig = new TrendStrategyConfig(
                    0,
                    0L,
                    2000L,
                    4000L,
                    null,
                    sym.symbol()
            );

            mutable.put(sym.symbol(), trendStrategyConfig);
        }

        return Map.copyOf(mutable);
    }

    private Map<String, List<Strategy>> loadStrategyRegistry(
            List<SymbolConfig> symbolConfigs, Map<String,
                    ThresholdStrategyConfig> thresholdStrategyConfigs,
            Map<String, TrendStrategyConfig> trendStrategyConfigs
    ) {
        Map<String, List<Strategy>> mutable = new HashMap<>();

        for (SymbolConfig sym : symbolConfigs)
        {
            ThresholdStrategyConfig thresholdStrategyConfig = thresholdStrategyConfigs.get(sym.symbol());
            Strategy thresholdStrategy = new ThresholdStrategy(thresholdStrategyConfig);

            TrendStrategyConfig trendStrategyConfig = trendStrategyConfigs.get(sym.symbol());
            Strategy trendStrategy = new TrendStrategy(trendStrategyConfig);

            mutable.put(
                    sym.symbol(),
                    List.of(
                            thresholdStrategy,
                            trendStrategy
                    )
            );
        }

        return Map.copyOf(mutable);
    }

    public TradingSimulation create(TradingSimulationConfig tradingSimulationConfig) {
        // 1. Derive configurations for strategies
        final Map<String, ThresholdStrategyConfig> thresholdStrategyConfigs =
                loadThresholdStrategyConfig(tradingSimulationConfig.symbols());
        final Map<String, TrendStrategyConfig> trendStrategyConfigs =
                loadTrendStrategyConfig(tradingSimulationConfig.symbols());

        final Map<String, List<Strategy>> strategyRegistry = loadStrategyRegistry(
                tradingSimulationConfig.symbols(),
                thresholdStrategyConfigs,
                trendStrategyConfigs
        );

        // 2. Universal variables per simulation
        final Clock clock = Clock.systemUTC();
        final int noOfSymbols = tradingSimulationConfig.symbols().size();

        // 3. Initialize market memory
        final PriceSource marketPriceStore = new MarketPriceStore();

        // 4. Initializing pipeline.
        // 4.1 PnL-Engine
        final PnLEngine pnLEngine =
                new PnLEngine(
                        tradingSimulationConfig.initialCapital(),
                        tradingSimulationConfig.transactionFee()
                );
        final ExecutionLogger executionLogger = new ExecutionLogger();

        // 4.2 Exchange
        final Exchange simulatedExchange =
                new SimulatedExchange(
                        tradingSimulationConfig.exchangeConfig(),
                        marketPriceStore,
                        clock
                );

        // 4.3 Execution-Engine
        final DefaultExecutionEngine defaultExecutionEngine =
                new DefaultExecutionEngine(
                        simulatedExchange,
                        tradingSimulationConfig.maxExecutionDuration(),
                        clock
                );
        defaultExecutionEngine.registerFillListener(executionLogger);
        defaultExecutionEngine.registerFillListener(pnLEngine);

        // 4.4 Risk-Manager
        final RiskManager defaultRiskManager =
                new DefaultRiskManager(
                        tradingSimulationConfig.structuralRiskConfig()
                );

        // 4.5 TradeDecision-Engine
        final DefaultTradeDecisionEngine defaultTradeDecisionEngine =
                new DefaultTradeDecisionEngine(
                        tradingSimulationConfig.decisionConfig(),
                        defaultRiskManager,
                        clock
                );
        defaultTradeDecisionEngine.registerExecutionEngine(defaultExecutionEngine);

        // 4.6 On-Signal (Strategy-Engine to PnL-Engine)
        Consumer<SignalEvent> onSignal = defaultTradeDecisionEngine::onSignal;

        // 4.7 Strategy-Engine
        final StrategyEngine strategyEngine =
                new StrategyEngine(
                        strategyRegistry,
                        onSignal
                );

        // 4.8 ExecutorService (bounded, single-threaded)
        final ExecutorService strategyExecutor;
        strategyExecutor =
                new ThreadPoolExecutor(
                        1,
                        1,
                        0L, TimeUnit.MILLISECONDS,
                        new ArrayBlockingQueue<>(10_000),
                        new ThreadPoolExecutor.CallerRunsPolicy()
                );

        // 4.9 On-Tick (Market-Engine to Strategy-Engine)
        Consumer<SymbolEvent> onTick =
                new Consumer<SymbolEvent> ()
                {
                    public void accept(SymbolEvent symbolEvent)
                    {
                        strategyExecutor.execute(
                                new Runnable()
                                {
                                    @Override
                                    public void run()
                                    {
                                        strategyEngine.onTick(symbolEvent);
                                    }
                                }
                        );
                    }
                };

        // 4.10 Market-Engine
        final MarketEngine marketEngine =
                new MarketEngine(
                        tradingSimulationConfig.symbols(),
                        noOfSymbols,
                        onTick,
                        marketPriceStore
                );

        return new TradingSimulation(
                UUID.randomUUID(),
                tradingSimulationConfig,
                SimulationStatus.CREATED,

                marketEngine,
                strategyEngine,
                defaultTradeDecisionEngine,
                defaultExecutionEngine,
                simulatedExchange,
                executionLogger,
                pnLEngine,

                clock,
                marketPriceStore,
                strategyExecutor
        );
    }
}

// load configs, create engines, wire pipelines

package com.trading.simulator.bootstrap;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import com.trading.simulator.decision.DefaultRiskManager;
import com.trading.simulator.decision.DefaultTradeDecisionEngine;
import com.trading.simulator.events.DecisionConfig;
import com.trading.simulator.events.ExchangeConfig;
import com.trading.simulator.events.RiskManager;
import com.trading.simulator.events.SignalEvent;
import com.trading.simulator.events.StructuralRiskConfig;
import com.trading.simulator.events.SymbolConfig;
import com.trading.simulator.events.SymbolEvent;
import com.trading.simulator.events.ThresholdStrategyConfig;
import com.trading.simulator.events.TrendStrategyConfig;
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
import com.trading.simulator.strategy.StrategyType;
import com.trading.simulator.strategy.ThresholdStrategy;
import com.trading.simulator.strategy.TrendStrategy;

public class TradingSimulatorBuilder
{
    private List<SymbolConfig> loadSymbolConfigs()
    {
        SymbolConfig symbolConfig;

        // Main: configuration of symbols
        List<SymbolConfig> mutable = new ArrayList<>();

        // Later need to add custom user input here.

        symbolConfig = new SymbolConfig("RELIANCE", 2850, 0.012, 0.00015, 4);
        mutable.add(symbolConfig);
        symbolConfig = new SymbolConfig("HDB", 1550, 0.010, 0.00012, 6);
        mutable.add(symbolConfig);
        symbolConfig = new SymbolConfig("BHARTIARTL.NS", 1250, 0.014, 0.00018, 8);
        mutable.add(symbolConfig);
        symbolConfig = new SymbolConfig("TCS", 3800, 0.009, 0.00010, 5);
        mutable.add(symbolConfig);
        symbolConfig = new SymbolConfig("IBN", 1100, 0.013, 0.00014, 3);
        mutable.add(symbolConfig);
        symbolConfig = new SymbolConfig("SBI", 820, 0.020, 0.00020, 7);
        mutable.add(symbolConfig);
        symbolConfig = new SymbolConfig("INFY", 1650, 0.011, -0.00011, 5);
        mutable.add(symbolConfig);
        symbolConfig = new SymbolConfig("BAJFINANCE.NS", 7200, 0.018, 0.00022, 9);
        mutable.add(symbolConfig);
        symbolConfig = new SymbolConfig("LT", 3600, 0.010, 0.00012, 7);
        mutable.add(symbolConfig);
        symbolConfig = new SymbolConfig("HINDUNILVR.NS", 2550, 0.008, 0.00008, 8);
        mutable.add(symbolConfig);

        return List.copyOf(mutable);
    }

    private Map<String, ThresholdStrategyConfig> loadThresholdStrategyConfig(List<SymbolConfig> symbolConfigs)
    {
        // Main: configuration of Threshold-config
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

    private Map<String, TrendStrategyConfig> loadTrendStrategyConfig(List<SymbolConfig> symbolConfigs)
    {
        // Main: configuration of trend-config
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
    )
    {
        // for now make threshold strategy for all symbols.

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

    private DecisionConfig loadDecisionConfig() {
        return new DecisionConfig(
            Duration.ofSeconds(3),
            Duration.ofMillis(200),
            Duration.ofSeconds(5),
            0.25,
            Map.of(
                StrategyType.MOMENTUM,       1.2, 
                StrategyType.MEAN_REVERSION, 1.0
            )
        );
    }

    private ExchangeConfig loadExchangeConfig()
    {
        return new ExchangeConfig(0.05, 3);
    }

    private StructuralRiskConfig loadStructuralRiskConfig()
    {
        return new StructuralRiskConfig(5);
    }

    private Duration loadMaxExecutionDuration()
    {
        return Duration.ofSeconds(5);
    }

    public TradingSystem build()
    {
        // 1. Initialize variable
        final List<SymbolConfig> symbolConfigs = loadSymbolConfigs();
        final Map<String, ThresholdStrategyConfig> thresholdStrategyConfigs = loadThresholdStrategyConfig(symbolConfigs);
        final Map<String, TrendStrategyConfig> trendStrategyConfigs = loadTrendStrategyConfig(symbolConfigs);
        final Map<String, List<Strategy>> strategyRegistry = loadStrategyRegistry(symbolConfigs, thresholdStrategyConfigs, trendStrategyConfigs);
        final DecisionConfig decisionConfig = loadDecisionConfig();
        final ExchangeConfig exchangeConfig = loadExchangeConfig();
        final StructuralRiskConfig structuralRiskConfig = loadStructuralRiskConfig();
        final Duration maxExecutionDuration = loadMaxExecutionDuration();

        // 2. Initialize market memory
        final PriceSource marketPriceStore = new MarketPriceStore();

        // 3. Universal variables
        final Clock clock = Clock.systemUTC();
        final int noOfSymbols = symbolConfigs.size();

        // 4. Initializing pipeline.

        // 4.1 PnL-Engine
        final PnLEngine pnLEngine = new PnLEngine(10_000_000.0, 0.0005);
        final ExecutionLogger executionLogger = new ExecutionLogger();

        // 4.2 Exchange
        final Exchange simulatedExchange = new SimulatedExchange(exchangeConfig, marketPriceStore, clock);

        // 4.3 Execution-Engine
        final DefaultExecutionEngine defaultExecutionEngine = new DefaultExecutionEngine(simulatedExchange, maxExecutionDuration, clock);
        defaultExecutionEngine.registerFillListener(executionLogger);
        defaultExecutionEngine.registerFillListener(pnLEngine);

        // 4.4 Risk-Manager
        final RiskManager defaultRiskManager = new DefaultRiskManager(structuralRiskConfig);

        // 4.5 TradeDecision-Engine
        final DefaultTradeDecisionEngine defaultTradeDecisionEngine = new DefaultTradeDecisionEngine(decisionConfig, defaultRiskManager, clock);
        defaultTradeDecisionEngine.registerExecutionEngine(defaultExecutionEngine);

        // 4.6 On-Signal (Strategy-Engine to PnL-Engine)
        Consumer<SignalEvent> onSignal = defaultTradeDecisionEngine::onSignal;

        // 4.7 Strategy-Engine
        final StrategyEngine strategyEngine = new StrategyEngine(strategyRegistry, onSignal);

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
        final MarketEngine marketEngine = new MarketEngine(symbolConfigs, noOfSymbols, onTick, marketPriceStore);

        TradingSystem tradingSystem = new TradingSystem(marketEngine, strategyExecutor);
        return tradingSystem;
    }
}

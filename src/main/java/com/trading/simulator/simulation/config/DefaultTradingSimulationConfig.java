package com.trading.simulator.simulation.config;

import com.trading.simulator.events.*;
import com.trading.simulator.simulation.TradingSimulationConfig;
import com.trading.simulator.strategy.StrategyType;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Laod default configurations
public final class DefaultTradingSimulationConfig
{
    private static List<SymbolConfig> loadSymbolConfigs() {
        SymbolConfig symbolConfig;
        List<SymbolConfig> mutable = new ArrayList<>();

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

    private static DecisionConfig loadDecisionConfig() {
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

    private static ExchangeConfig loadExchangeConfig()
    {
        return new ExchangeConfig(0.05, 3);
    }

    private static StructuralRiskConfig loadStructuralRiskConfig()
    {
        return new StructuralRiskConfig(5);
    }

    private static Duration loadMaxExecutionDuration()
    {
        return Duration.ofSeconds(5);
    }

    public static TradingSimulationConfig create() {
        return new TradingSimulationConfig(
                loadSymbolConfigs(),
                loadDecisionConfig(),
                loadExchangeConfig(),
                loadStructuralRiskConfig(),
                loadMaxExecutionDuration(),
                100_000.00,
                0.03
        );
    }
}

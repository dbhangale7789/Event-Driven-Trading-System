package com.trading.simulator.simulation;

import com.trading.simulator.events.DecisionConfig;
import com.trading.simulator.events.ExchangeConfig;
import com.trading.simulator.events.StructuralRiskConfig;
import com.trading.simulator.events.SymbolConfig;

import java.time.Duration;
import java.util.List;

public record TradingSimulationConfig(
        List<SymbolConfig> symbols,
        DecisionConfig decisionConfig,
        ExchangeConfig exchangeConfig,
        StructuralRiskConfig structuralRiskConfig,
        Duration maxExecutionDuration,
        double initialCapital,
        double transactionFee
)
{}

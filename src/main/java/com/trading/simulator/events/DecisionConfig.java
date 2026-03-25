// DecisionConfig:
//      Bootstrap decide the parameters of Trade-Decision-Engine

package com.trading.simulator.events;

import java.time.Duration;
import java.util.Map;

import com.trading.simulator.strategy.StrategyType;

public record DecisionConfig
(
    Duration signalWindow,
    Duration minSignalGap,
    Duration actionCooldown,
    double ignoreThreshold,
    Map<StrategyType, Double> strategyWeights
) {}

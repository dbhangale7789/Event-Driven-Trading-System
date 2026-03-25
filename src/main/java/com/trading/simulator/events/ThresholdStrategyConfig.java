// Threshold strategy configurations
//      1. minThreshold
//      2. maxthreshold
//      3. h - hysteresis factor
//      4. symbol which threshold strategy is working.

package com.trading.simulator.events;

public record ThresholdStrategyConfig
(
    double minThreshold,
    double maxthreshold,
    double h,
    String symbol
) {}

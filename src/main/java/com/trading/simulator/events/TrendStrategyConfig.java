// Trend strategy configuration:
//      1. persistenceCap
//      2. lastUpdateTs
//      3. symbol which trend strategy is working.

package com.trading.simulator.events;

import java.time.Instant;

public record TrendStrategyConfig
(
    int lastDirection,
    long persistenceDurationMs,
    long persistenceCapMs,
    long staleGapMs,
    Instant lastUpdateTs,
    String symbol
) {}

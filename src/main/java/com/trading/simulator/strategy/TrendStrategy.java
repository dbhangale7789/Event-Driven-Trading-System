//  Trend-Strategy:
//      Stateful, memory-driven strategy.

package com.trading.simulator.strategy;

import java.time.Duration;
import java.time.Instant;

import com.trading.simulator.events.RawSignal;
import com.trading.simulator.events.Signal;
import com.trading.simulator.events.SymbolEvent;
import com.trading.simulator.events.TrendStrategyConfig;

public class TrendStrategy implements Strategy
{
    private int lastDirection;                  // +1, -1, 0
    private long persistenceDurationMs;         // accumulated time
    private long persistenceCapMs;              // time-based cap
    private long staleGapMs;                    // reset trend
    private Instant lastUpdateTs;

    public TrendStrategy(TrendStrategyConfig trendStrategyConfig)
    {
        this.lastDirection = trendStrategyConfig.lastDirection();
        this.persistenceDurationMs = trendStrategyConfig.persistenceDurationMs();
        this.persistenceCapMs = trendStrategyConfig.persistenceCapMs();
        this.staleGapMs = trendStrategyConfig.staleGapMs();
        this.lastUpdateTs = trendStrategyConfig.lastUpdateTs();
    }

    @Override
    public RawSignal evaluateTick(SymbolEvent symbolEvent)
    {
        Signal signal = Signal.HOLD;
        double confidence = 0.0;
        RawSignal rawSignal = new RawSignal(signal, confidence);

        int currDirection = 0;
        // Direction detection
        if (symbolEvent.currPrice() > symbolEvent.lastPrice())
            currDirection = 1;
        else if (symbolEvent.currPrice() < symbolEvent.lastPrice())
            currDirection = -1;

        Instant currTs = symbolEvent.timestamp();

        // If this is first tick.
        if (lastUpdateTs == null)
        {
            lastUpdateTs = symbolEvent.timestamp();
            lastDirection = currDirection;
            return rawSignal;
        }

        long deltaTimeMs = Duration.between(lastUpdateTs, currTs).toMillis();

        if (deltaTimeMs < 0)
        {
            // out-of-order tick -> Ignore.
            return rawSignal;
        }

        // Persistence
        // stale trend reset
        if (deltaTimeMs > staleGapMs)
        {
            persistenceDurationMs = 0;
            lastDirection = 0;
        }
        // direction persistence
        if ((lastDirection == currDirection) && (currDirection != 0))
            persistenceDurationMs += deltaTimeMs;
        else
            persistenceDurationMs = deltaTimeMs;

        lastDirection = currDirection;
        lastUpdateTs = currTs;

        // strength
        double strength = Math.min( ( (double) persistenceDurationMs / persistenceCapMs), 1.0);

        // Signal
        if (persistenceDurationMs >= persistenceCapMs)
        {
            if (currDirection == 1)
                signal = Signal.BUY;
            else if (currDirection == -1)
                signal = Signal.SELL;

            // confidence
            confidence = strength;
        }

        // rawSignal
        rawSignal = new RawSignal(signal, confidence);
        return rawSignal;
    }

    @Override
    public StrategyType type()
    {
        return StrategyType.MOMENTUM;
    }
}

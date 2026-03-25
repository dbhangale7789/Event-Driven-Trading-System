// strategy interface

package com.trading.simulator.strategy;

import com.trading.simulator.events.SymbolEvent;
import com.trading.simulator.events.RawSignal;

public interface Strategy
{
    RawSignal evaluateTick(SymbolEvent symbolEvent);

    StrategyType type();

    default String name()
    {
        return this.getClass().getSimpleName();
    }
}

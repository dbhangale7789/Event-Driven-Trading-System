//      1. Take tickets from Market-Engine. 
//      2. Run and maintain different strategies running state.
//      3. Emit signal to TradeDecisionEngine.

package com.trading.simulator.strategy;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.trading.simulator.events.RawSignal;
import com.trading.simulator.events.Signal;
import com.trading.simulator.events.SignalEvent;
import com.trading.simulator.events.SymbolEvent;

public class StrategyEngine
{
    private final Map<String, List<Strategy>> strategyRegistry;
    private final Consumer<SignalEvent> onSignal;

    public StrategyEngine(Map<String, List<Strategy>> strategyRegistry, Consumer<SignalEvent> onSignal)
    {
        this.strategyRegistry = strategyRegistry;
        this.onSignal = onSignal;
    }

    public void onTick(SymbolEvent tick)
    {
        List<Strategy> strategies = strategyRegistry.get(tick.symbol());

        if (strategies == null || strategies.isEmpty())
            return;

        for (Strategy strategy : strategies)
        {
            RawSignal rawSignal = strategy.evaluateTick(tick);

            if (rawSignal.signal() != Signal.HOLD)
            {
                SignalEvent signalEvent =
                    new SignalEvent(
                        tick.symbol(),
                        rawSignal.signal(),
                        tick.timestamp(),
                        strategy.name(),
                        rawSignal.confidence(),
                        strategy.type()
                    );
                
                onSignal.accept(signalEvent);
            }
        }
    }
}

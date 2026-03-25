// Trade-Decision-Engine:
//      Interface for "Trade-Decision-Engine"

package com.trading.simulator.decision;

import com.trading.simulator.events.SignalEvent;

public interface TradeDecisionEngine
{
    public void onSignal(SignalEvent signalEvent);
}

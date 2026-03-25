// ExecutionEngine interface

package com.trading.simulator.execution;

import com.trading.simulator.events.TradeAction;

public interface ExecutionEngine
{
    public void execute(TradeAction tradeAction);
}

// Fill-Listener
//      Listen to Fill event, such as observers and PnL-engine

package com.trading.simulator.pnl;

import com.trading.simulator.exchange.Fill;

public interface FillListener
{
    public void onFill(Fill fill);
}

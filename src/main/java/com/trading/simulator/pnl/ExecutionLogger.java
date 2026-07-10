// Observer:
//      Log Fill events
// This is for DB log

package com.trading.simulator.pnl;

import com.trading.simulator.exchange.Fill;

public class ExecutionLogger implements FillListener
{
//     private int count = 0;

    @Override
    public void onFill(Fill fill)
    {
//         // Testing
//         System.out.println(
//             count +
//             " ExchangeOrderID: " + fill.exchangeOrderID() +
//             " ClientOrderID: " + fill.clientOrderID() +
//             " Symbol: " + fill.symbol() +
//             " Side: " + fill.side() +
//             " Filled Qty: " + fill.filledQty() +
//             " Price: " + fill.price() +
//             " Timestamp: " + fill.timestamp()
//         );
//
//         count++;
    }
}

// Position:
//      Maintains Position of Per-Symbol Position for PnL-Engine

package com.trading.simulator.pnl;

final class Position
{
    final String symbol;

    int netQty;                     // Signed
    double avgEntryPrice;           // Only if netQty != 0
    double realizedPnL;
    
    public Position(String symbol)
    {
        this.symbol = symbol;
        this.netQty = 0;
        this.realizedPnL = 0.0;
    }
}

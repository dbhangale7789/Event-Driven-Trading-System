//  SymbolConfig: contains all information about a single symbol.
//      This is event will be passed in form of List from "Main" class to "MarketEngine".

package com.trading.simulator.events;

public record SymbolConfig
(
    String symbol,
    double startPrice,
    double volatility,
    double drift,
    int tickRate
) {}

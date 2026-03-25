// Handle one symbol with all it's variables
//      Must Handle volatility, drift, starting price, ticket rate, etc
//      Return in form of "SymbolEvent".
//      ticketRate: must be int, and in form of "tickets/sec".
//      Constructor: symbol, ticketRate, startingPrice, volatility, drift

package com.trading.simulator.market;

import com.trading.simulator.events.SymbolEvent;

public class SymbolProcessEngine
{
    private final String symbol;
    private final PriceSource marketPriceStore;
    private PriceGeneratorEngine priceGeneratorEngine;

    public SymbolProcessEngine(String symbol, double startingPrice, double volatility, double drift, int tickRate, PriceSource marketPriceStore)
    {
        this.symbol = symbol;
        this.marketPriceStore = marketPriceStore;
        priceGeneratorEngine = new PriceGeneratorEngine(startingPrice, volatility, drift, tickRate);
    }

    // Generate a ticket in "SymbolEvent" form.
    public SymbolEvent generateTick()
    {
        double nextPrice = priceGeneratorEngine.nextPrice();
        double lastPrice = priceGeneratorEngine.getLastClosedPrice();
        
        marketPriceStore.updatePrice(symbol, lastPrice);
        SymbolEvent symbolEvent = new SymbolEvent(symbol, lastPrice, nextPrice);

        return symbolEvent;
    }
}

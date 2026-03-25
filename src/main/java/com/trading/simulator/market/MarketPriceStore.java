// Store latest price per symbol

package com.trading.simulator.market;

import java.util.concurrent.ConcurrentHashMap;

public final class MarketPriceStore implements PriceSource
{
    private final ConcurrentHashMap<String, Double> lastCommittedPrice = new ConcurrentHashMap<>();

    @Override
    public void updatePrice(String symbol, double price)
    {
        lastCommittedPrice.put(symbol, price);
    }

    @Override
    public double getCurrentPrice(String symbol)
    {
        return lastCommittedPrice.get(symbol);
    }
}

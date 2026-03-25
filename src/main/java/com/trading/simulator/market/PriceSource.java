// Price-Source interface:
//      Have method to get current price.

package com.trading.simulator.market;

public interface PriceSource
{
    public void updatePrice(String symbol, double price);
    public double getCurrentPrice(String symbol);
}

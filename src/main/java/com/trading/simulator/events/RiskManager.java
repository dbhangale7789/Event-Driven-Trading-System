// RiskManager:
//      Give boolean reply to Trade-Action decision. Use strict Risk policy.

package com.trading.simulator.events;

public interface RiskManager
{
    public boolean allows(TradeAction tradeAction, ExposureState exposureState);
}

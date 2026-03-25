// Start point of application

package com.trading.simulator.bootstrap;

public class TradingSimulatorApplication
{
    public static void main(String[] args)
    {
        TradingSimulatorBuilder tradingSimulatorBuilder = new TradingSimulatorBuilder();
        TradingSystem tradingSystem = tradingSimulatorBuilder.build();

        tradingSystem.start();
    }
}

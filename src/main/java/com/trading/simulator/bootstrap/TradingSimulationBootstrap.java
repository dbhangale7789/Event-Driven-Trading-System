package com.trading.simulator.bootstrap;

import com.trading.simulator.simulation.SimulationFactory;
import com.trading.simulator.simulation.TradingSimulation;
import com.trading.simulator.simulation.TradingSimulationConfig;
import com.trading.simulator.simulation.config.DefaultTradingSimulationConfig;

public class TradingSimulationBootstrap
{
    public static void main(String[] args) throws InterruptedException {
        TradingSimulationConfig tradingSimulationConfig = DefaultTradingSimulationConfig.create();
        SimulationFactory  factory = new SimulationFactory();
        TradingSimulation simulation = factory.create(tradingSimulationConfig);
        simulation.start();

        Thread.sleep(10000);
        simulation.stop();
    }
}

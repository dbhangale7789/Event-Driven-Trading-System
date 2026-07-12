package com.trading.simulator.config;

import com.trading.simulator.service.SimulationService;
import com.trading.simulator.simulation.SimulationFactory;
import com.trading.simulator.simulation.SimulationManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TradingConfiguration
{
    @Bean
    public SimulationFactory simulationFactory(){
        return new SimulationFactory();
    }

    @Bean
    public SimulationManager simulationManager(
            SimulationFactory simulationFactory
    ){
        return new SimulationManager(simulationFactory);
    }

    @Bean
    public SimulationService simulationService(
            SimulationManager simulationManager
    ){
        return new SimulationService(simulationManager);
    }
}

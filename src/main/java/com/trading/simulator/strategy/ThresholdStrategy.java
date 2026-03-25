// Threshold strategy
//      Triggers a trading action when a stock’s price moves outside a predefined range.
//      If the price falls below the minimum threshold, a BUY signal is generated.
//      If the price rises above the maximum threshold, a SELL signal is generated.

package com.trading.simulator.strategy;

import com.trading.simulator.events.RawSignal;
import com.trading.simulator.events.Signal;
import com.trading.simulator.events.SymbolEvent;
import com.trading.simulator.events.ThresholdState;
import com.trading.simulator.events.ThresholdStrategyConfig;
import com.trading.simulator.util.MathUtils;

public class ThresholdStrategy implements Strategy
{
    private double minThreshold;
    private double maxThreshold;
    private double buyEntry;
    private double buyExit;
    private double sellEntry;
    private double sellExit;
    private double h;

    private ThresholdState thresholdState = ThresholdState.NONE;

    public ThresholdStrategy(ThresholdStrategyConfig thresholdStrategyConfig)
    {
        // this.symbol = thresholdStrategyConfig.symbol();
        minThreshold = thresholdStrategyConfig.minThreshold();
        maxThreshold = thresholdStrategyConfig.maxthreshold();

        buyEntry = minThreshold;
        buyExit = minThreshold + thresholdStrategyConfig.h();
        sellExit = maxThreshold - thresholdStrategyConfig.h();
        sellEntry = maxThreshold;

        h = thresholdStrategyConfig.h();
    }

    // private void setMinThreshold(double minThreshold)
    // {
    //     this.minThreshold = minThreshold;
    // }

    // private void setMaxThreshold(double maxThreshold)
    // {
    //     this.maxThreshold = maxThreshold;
    // }

    @Override
    public RawSignal evaluateTick(SymbolEvent symbolEvent)
    {
        Signal signal = Signal.HOLD;

        // Handle Exit
        if ((thresholdState == ThresholdState.LONG) && (symbolEvent.currPrice() > buyExit))
        {
            thresholdState = ThresholdState.NONE;
        }
        else if ((thresholdState == ThresholdState.SHORT) && (symbolEvent.currPrice() < sellExit))
        {
            thresholdState = ThresholdState.NONE;
        }

        // Handle entries (ONLY if state == NONE)
        if (thresholdState == ThresholdState.NONE)
        {
            if ((symbolEvent.currPrice() < buyEntry))
            {
                signal = Signal.BUY;
                thresholdState = ThresholdState.LONG;
            }
            else if ((symbolEvent.currPrice() > sellEntry))
            {
                signal = Signal.SELL;
                thresholdState = ThresholdState.SHORT;
            }
        }

        // confidence calculation
        double confidence = 0.0;

        if (signal == Signal.BUY)
        {
            confidence = MathUtils.clamp( (buyEntry - symbolEvent.currPrice()) / h, 0.00, 1.00);
        }
        else if (signal == Signal.SELL)
        {
            confidence = MathUtils.clamp( (symbolEvent.currPrice() - sellEntry) / h, 0.00, 1.00);
        }

        RawSignal rawSignal = new RawSignal(signal, confidence);
        return rawSignal;
    }

    @Override
    public StrategyType type()
    {
        return StrategyType.MEAN_REVERSION;
    }
}

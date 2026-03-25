// To generate random price
// Inputs: 
//      1. startPrice: Strating price of symbol while initialization.
//      2. volatility: Short-term randomness / uncertainty
//      3. drift: Long-term directional tendency (Upward or Downward bias)

package com.trading.simulator.market;

import java.util.concurrent.ThreadLocalRandom;

public class PriceGeneratorEngine
{
    private double secondLastPrice;
    private double lastPrice;
    private double fairValue;       // long term anchor; slow speed.

    private final double volatility;
    private final double drift;
    private final double kappa;     // mean reversion speed
    private final double dt;        // seconds per tick

    public PriceGeneratorEngine(double startPrice, double volatility, double drift, int tickRate)
    {
        this.secondLastPrice = startPrice;
        this.lastPrice = startPrice;
        this.fairValue = startPrice;

        this.volatility = volatility;
        this.drift = drift;

        this.dt = 1.0 / tickRate;

        // half-life based reversion (20s is ideal)
        double halfLifeSeconds = 20.0;
        this.kappa = Math.log(2) / halfLifeSeconds;
    }

    // To avoid race-condition, as may last-price is currently generating.
    // secondLastPrice is committed.
    public double getLastClosedPrice()
    {
        return secondLastPrice;
    }

    // Generating next one price based on lstPrice, drift and volatility.
    public synchronized double nextPrice()
    {
        // 1. Drift fair value (slow)
        fairValue *= Math.exp(drift * dt);

        // 2. Mean reversion pull
        double pull = kappa * (fairValue - lastPrice) * dt;

        // 3. Volatility noise
        double noise = 
            lastPrice * 
            volatility *
            Math.sqrt(dt) *
            ThreadLocalRandom.current().nextGaussian();

        double next = lastPrice + pull + noise;

        // Negative price protection, generating only positive values.
        if (next < 0) next = lastPrice;

        secondLastPrice = lastPrice;
        lastPrice = next;

        return roundOff(next);
    }

    // 2 decimal roundingOff.
    private double roundOff(double price)
    {
        return Math.round(price * 100.0) / 100.0;
    }    
}

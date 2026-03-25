// Exchange config
//      From bootstrap to Exchange implementation
//      1. rejectionProbability [0.0, 1.0]
//      2. maxPartialChunkSize  // here 1 qty as Indian stock market don't allow partial share like 0.5
//      3. slippageStdDev

package com.trading.simulator.events;

public record ExchangeConfig
(
    double rejectionProbability,
    int maxPartialChunkSize
) {}

// Threshold state: help to BUY and SELL decision
//          BUY only if state ≠ LONG
//          BUY only if state ≠ LONG

package com.trading.simulator.events;

public enum ThresholdState
{
    NONE,
    LONG,
    SHORT
}

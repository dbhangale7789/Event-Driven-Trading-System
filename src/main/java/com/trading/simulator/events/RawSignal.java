// RawSignal:
//      delivering RawSignal (Signal, confidence) from strategy-class to strategy-engine.

package com.trading.simulator.events;

public record RawSignal
(
    Signal signal,
    double confidence
) {}

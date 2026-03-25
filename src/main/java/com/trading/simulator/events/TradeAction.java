// TradeAction
//      The record/event will transfer from Trade-Decision-engine to execution-engine.
//      Final output of trade-decision output.

package com.trading.simulator.events;

import java.time.Instant;

public record TradeAction
(
    String symbol,
    TradeActionType tradeActionType,
    Side side,
    int quantity,
    double confidence,
    Instant timestamp,
    String reason
) {}

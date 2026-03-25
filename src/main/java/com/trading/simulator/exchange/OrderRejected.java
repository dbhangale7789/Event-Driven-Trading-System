// OrderRejected
//      Order rejected by exchage

package com.trading.simulator.exchange;

import java.time.Instant;

import java.util.UUID;

public record OrderRejected
(
    String exchangeOrderID,
    UUID clientOrderID,
    String reason,
    Instant timestamp
) implements ExchangeEvent { }

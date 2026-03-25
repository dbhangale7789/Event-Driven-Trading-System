// ExchangeEvent: sealed interface, permits only FIll and OrderRejected

package com.trading.simulator.exchange;

public sealed interface ExchangeEvent permits Fill, OrderRejected { }

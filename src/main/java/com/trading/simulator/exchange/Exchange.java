// Exchange interface

package com.trading.simulator.exchange;

import java.util.List;

public interface Exchange
{
    public List<ExchangeEvent> submit(OrderIntent OrderIntent);
}

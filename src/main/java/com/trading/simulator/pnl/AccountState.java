// AccountState:
//      Global Account State

package com.trading.simulator.pnl;

final class AccountState
{
    final double initialCapital;

    double currentCapital;
    double totalRealizedPnL;
    double totalFeesPaid;

    public AccountState(double initialCapital)
    {
        this.initialCapital = initialCapital;
        this.currentCapital = initialCapital;
    }
}

// PnL Engine:
//      Accounting each Fill

package com.trading.simulator.pnl;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;

import java.util.List;
import java.util.Map;

import com.trading.simulator.events.Side;
import com.trading.simulator.exchange.Fill;
import com.trading.simulator.simulation.snapshot.PortfolioSnapshot;
import com.trading.simulator.simulation.snapshot.PositionSnapshot;

public final class PnLEngine implements FillListener
{
    private final Map<String, Position> positions = new HashMap<>();
    private final AccountState account;
    private final double feeRate;

    private static final DecimalFormat DF = new DecimalFormat("#,##0.00");

    public PnLEngine(double initialCapital, double feeRate) {
        this.account = new AccountState(initialCapital);
        this.feeRate = feeRate;
    }

    @Override
    public void onFill(Fill fill) {
        String symbol = fill.symbol();
        int qty = fill.filledQty();
        double price = fill.price();
        Side side = fill.side();
        int signedQty = (side == Side.BUY) ? +qty : -qty;

        // Load/Initialize Position
        Position position = positions.get(symbol);
        if (position == null)
        {
            position = new Position(symbol);
            positions.put(symbol, position);
        }

        // Fees
        double tradeValue = Math.abs(qty * price);
        double fee = tradeValue * feeRate;

        account.totalFeesPaid += fee;
        account.currentCapital -= fee;

        // Accounting
        // Case A: OPEN or ADD
        if ((position.netQty == 0) || (Integer.signum(position.netQty) == Integer.signum(signedQty)))
        {
            int newQty = position.netQty + signedQty;

            if (position.netQty == 0)
            {
                position.avgEntryPrice = price;
            }
            else
            {
                position.avgEntryPrice = 
                    (Math.abs(position.netQty) * position.avgEntryPrice + Math.abs(signedQty) * price) /
                    Math.abs(newQty);
            }

            position.netQty = newQty;

            logState(fill, position, fee);
            return;
        }

        // Case B: Partial close
        if (Math.abs(signedQty) < Math.abs(position.netQty))
        {
            int closedQty = Math.abs(signedQty);
            double pnlPerUnit = price - position.avgEntryPrice;

            double realizedPnL = closedQty * pnlPerUnit * Integer.signum(position.netQty);

            position.realizedPnL += realizedPnL;
            account.totalRealizedPnL += realizedPnL;
            account.currentCapital += realizedPnL;

            position.netQty += signedQty;

            logState(fill, position, fee);
            return;
        }

        // Case C: Full close
        if (Math.abs(signedQty) == Math.abs(position.netQty))
        {
            int closedQty = Math.abs(position.netQty);
            double pnlPerUnit = price - position.avgEntryPrice;

            double realizedPnL = closedQty * pnlPerUnit * Integer.signum(position.netQty);

            position.realizedPnL += realizedPnL;
            account.totalRealizedPnL += realizedPnL;
            account.currentCapital += realizedPnL;

            position.netQty = 0;
            position.avgEntryPrice = 0.0;   // undefined by convention

            logState(fill, position, fee);
            return;
        }

        // Case D: Reversal
        int closingQty = Math.abs(position.netQty);
        int openingQty = Math.abs(signedQty) - closingQty;

        double pnlPerUnit = price - position.avgEntryPrice;
        double realizedPnL = closingQty * pnlPerUnit * Integer.signum(position.netQty);

        position.realizedPnL += realizedPnL;
        account.totalRealizedPnL += realizedPnL;
        account.currentCapital += realizedPnL;

        position.netQty = Integer.signum(signedQty) * openingQty;
        position.avgEntryPrice = price;

        logState(fill, position, fee);
    }

    private void logState(Fill fill, Position position, double fee) {
        System.out.println("────────────────────────────────────────");
        System.out.println("[PNL UPDATE]");
        System.out.println("Symbol           : " + fill.symbol());
        System.out.println("Fill             : " + fill.side() + " " +
                           fill.filledQty() + " @ " + fill.price());
        System.out.println("Net Qty          : " + position.netQty);
        System.out.println("Avg Entry Price  : " +
                (position.netQty == 0 ? "N/A" : position.avgEntryPrice));
        System.out.println("Realized PnL     : " + position.realizedPnL);
        System.out.println("Fee Paid         : " + fee);
        System.out.println("Total Fees       : " + account.totalFeesPaid);
        // System.out.println("Account Capital  : " + account.currentCapital);      // Default JVM display
        System.out.println("Account Capital  : " + DF.format(account.currentCapital));
        System.out.println("────────────────────────────────────────");
    }

    public PortfolioSnapshot getPortfolioSnapshot() {
        return new PortfolioSnapshot(
                account.currentCapital,
                account.totalRealizedPnL,
                account.totalFeesPaid
        );
    }

    public List<PositionSnapshot> getPositionSnapshots() {
        List<PositionSnapshot> positionSnapshots = new ArrayList<>();

        for (Position pos: positions.values())
        {
            positionSnapshots.add(
                    new PositionSnapshot(
                            pos.symbol,
                            pos.netQty,
                            pos.avgEntryPrice,
                            pos.realizedPnL
                    )
            );
        }

        return positionSnapshots;
    }
}

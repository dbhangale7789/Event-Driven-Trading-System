// Default-Risk-Manager
//      Run default risk policy.
//      only takes size of position in consideration.
//      later we can introduce composite risk manager which take consideration of copital.

package com.trading.simulator.decision;

import com.trading.simulator.events.ExposureState;
import com.trading.simulator.events.StructuralRiskConfig;
import com.trading.simulator.events.RiskManager;
import com.trading.simulator.events.TradeAction;

public final class DefaultRiskManager implements RiskManager
{
    private final StructuralRiskConfig structuralRiskConfig;

    public DefaultRiskManager(StructuralRiskConfig structuralRiskConfig)
    {
        this.structuralRiskConfig = structuralRiskConfig;
    }

    @Override
    public boolean allows(TradeAction tradeAction, ExposureState state)
    {
        int maxSize = structuralRiskConfig.maxPositionSizePerSymbol();
        int actionQty = tradeAction.quantity();
        int currentQty = state.getQuantity();

        switch (tradeAction.tradeActionType())
        {
            case OPEN -> {
                // can't open if already open
                if (state.isOpen()) return false;

                // limit check
                return ((actionQty > 0) && (actionQty <= maxSize));
            }

            case ADD -> {
                // existing position
                if (!state.isOpen()) return false;

                // ADD must be in same direction
                if (state.getSide()!= tradeAction.side()) return false;

                // limit check
                int newQty = currentQty + actionQty;
                return ((actionQty > 0) && (newQty <= maxSize));
            }

            case REVERSE -> {
                // reverse: close existing and open opposite side
                return ((actionQty > 0) && (actionQty <= maxSize));
            }

            case CLOSE -> {
                // always allow
                return true;
            }

            case IGNORE -> {
                return false;
            }

            default -> {
                return false;
            }
        }
    }
}

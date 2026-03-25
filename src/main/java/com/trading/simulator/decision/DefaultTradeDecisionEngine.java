//  downstream of strategyEngine
//      consume intent.
//      Solve strategy confilct by Majority vate, weighted confidence or Priority strategy.
//      Cooldown engine

package com.trading.simulator.decision;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.trading.simulator.execution.ExecutionEngine;
import com.trading.simulator.events.DecisionConfig;
import com.trading.simulator.events.ExposureState;
import com.trading.simulator.events.RiskManager;
import com.trading.simulator.events.Side;
import com.trading.simulator.events.SignalEvent;
import com.trading.simulator.events.TradeAction;
import com.trading.simulator.events.TradeActionType;

public class DefaultTradeDecisionEngine implements TradeDecisionEngine
{
    private List<ExecutionEngine> executionEngines;

    private final Map<String, ExposureState> positions = new HashMap<>();
    private final Map<String, Deque<SignalEvent>> signalBuffers = new HashMap<>();

    private final DecisionConfig decisionConfig;
    private final RiskManager defaultRiskManager;
    private final Clock clock;

    public DefaultTradeDecisionEngine(
        DecisionConfig decisionConfig,
        RiskManager defaultRiskManager,
        Clock clock
    )
    {
        this.decisionConfig = decisionConfig;
        this.defaultRiskManager = defaultRiskManager;
        this.clock = clock;

        executionEngines = new ArrayList<>();
    }

    @Override
    public void onSignal(SignalEvent signalEvent)
    {
        Instant now = clock.instant();
        String symbol = signalEvent.symbol();

        // 1. signal debounce
        ExposureState state = positions.computeIfAbsent(symbol, s -> new ExposureState());
        Instant lastSignalTime = state.getLastSignalTime();

        // If signal received too soon after previous onw, ignore it directly
        if (lastSignalTime != null)
        {
            Duration gap = Duration.between(lastSignalTime, now);

            if (gap.compareTo(decisionConfig.minSignalGap()) < 0)
                return ;
        }

        // 2. buffer signal
        Deque<SignalEvent> buffer = signalBuffers.computeIfAbsent(symbol, s -> new ArrayDeque<>());
        buffer.add(signalEvent);

        // Remove old, irrelevant signals
        Instant cutOffTime = now.minus(decisionConfig.signalWindow());

        while(!buffer.isEmpty())
        {
            SignalEvent oldest = buffer.peekFirst();

            if (oldest.timestamp().isBefore(cutOffTime))
                buffer.pollFirst();     // remove old signal
            else
                break;
        }

        // 3. aggregate
        double buyScore = 0.0;
        double sellScore = 0.0;

        // Iterate over buffered signal
        for (SignalEvent bufferedSignal : buffer)
        {
            Double weight = decisionConfig.strategyWeights().get(bufferedSignal.strategyType());

            if (weight == null) continue;

            double weightedConfidence = bufferedSignal.confidence() * weight;

            switch (bufferedSignal.signal())
            {
                case BUY:
                    buyScore += weightedConfidence;
                    break;
                case SELL:
                    sellScore += weightedConfidence;
                    break;
                case HOLD:
            }
        }

        double netScore = buyScore - sellScore;
        // Positive -> BUY bias
        // Negative -> SELL bias
        // near zero -> ignore

        if (Math.abs(netScore) < decisionConfig.ignoreThreshold()) return;

        // 4. derive intent
        Side intent = netScore > 0 ? Side.BUY : Side.SELL;

        // 5. evaluate position
        boolean hasPosition = state.isOpen();
        Side positionSide = state.getSide();

        TradeActionType  tradeActionType;

        if (!hasPosition)
        {
            tradeActionType = TradeActionType.OPEN;
        }
        else
        {
            if (positionSide == intent)
            {
                tradeActionType = TradeActionType.ADD;
            }
            else
            {
                tradeActionType = TradeActionType.REVERSE;
            }
        }

        Instant actionInstant = clock.instant();

        // 6. cooldown
        Instant lastActionTime = state.getLastActionTime();

        if (lastActionTime != null)
        {
            Duration sinceLastAction = Duration.between(lastActionTime, actionInstant);

            // cooldown
            if (sinceLastAction.compareTo(decisionConfig.actionCooldown()) < 0) return;
        }

        // 7. risk check
        int orderQuantity = 1;

        TradeAction candidateAction = new TradeAction(
            symbol,
            tradeActionType,
            intent,
            orderQuantity,
            Math.abs(netScore),
            actionInstant,
            "Pre-risk-check"
        );

        boolean allowed = defaultRiskManager.allows(candidateAction, state);

        // return if too risky
        if (!allowed) return;

        // 8. emit action (also update positionState)
        switch (tradeActionType)
        {
            case OPEN -> {
                state.open(intent, orderQuantity);
            }

            case ADD -> {
                state.add(orderQuantity);
            }

            case REVERSE -> {
                state.reverse(intent, orderQuantity);
            }

            case CLOSE -> {
                state.close();
            }

            default -> {
                return ;
            }
        }

        TradeAction finalAction = new TradeAction(
            symbol,
            tradeActionType,
            intent,
            orderQuantity,
            Math.abs(netScore),
            actionInstant,
            "Default-Trade-Decision-Engine"
        );

        // update last action time
        state.updateLastActionTime(actionInstant);

        emitTradeAction(finalAction);
    }

    public void registerExecutionEngine(ExecutionEngine executionEngine)
    {
        this.executionEngines.add(executionEngine);
    }

    private void emitTradeAction(TradeAction tradeAction)
    {
        for (ExecutionEngine engine : executionEngines)
        {
            engine.execute(tradeAction);
        }
    }
}

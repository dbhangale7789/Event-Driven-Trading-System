// PositionState:
//      represent position / opinion as far on a single symbol

package com.trading.simulator.events;

import java.time.Instant;

public final class ExposureState
{
    private Side side;
    private int quantity;
    private Instant lastActionTime;
    private Instant lastSignalTime;

    public ExposureState()
    {
        this.side = null;
        quantity = 0;
        this.lastActionTime = null;
    }

    public boolean isOpen()
    {
        return quantity > 0;
    }

    public Side getSide() {
        return side;
    }

    public int getQuantity() {
        return quantity;
    }

    public Instant getLastActionTime() {
        return lastActionTime;
    }

    public Instant getLastSignalTime() {
        return lastSignalTime;
    }

    public void open(Side side, int quantity)
    {
        if (quantity <= 0)
        {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        this.side = side;
        this.quantity = quantity;
    }

    public void add(int qty)
    {
        if (!isOpen())
        {
            throw new IllegalStateException("Cannot add to closed position");
        }
        if (qty <= 0)
        {
            throw new IllegalArgumentException("Add quantity must be positive");
        }
        this.quantity += qty;
    }

    public void reverse(Side newSide, int qty)
    {
        if (qty <= 0)
        {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.side = newSide;
        this.quantity = qty;
    }

    public void close()
    {
        this.side = null;
        this.quantity = 0;
    }

    public void updateLastActionTime(Instant lastActionTime)
    {
        this.lastActionTime = lastActionTime;
    }

    public void updateLastSignalTime(Instant lastSignalTime)
    {
        this.lastSignalTime = lastSignalTime;
    }
}

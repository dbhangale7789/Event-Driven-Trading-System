// Math functions needed.

package com.trading.simulator.util;

public final class MathUtils
{
    private MathUtils() {}      // prevent instantiation

    public static double clamp(double value, double min, double max)
    {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }
}

// Symbol Event: Contains all information about a symbol ticket.
//      Using "record" key word: modern way, where every field is "private final".
//      records are final, immutable, Transparent (constructors, equals, hashcode are predictable), data carrier.
//      record automatically generates: "private final" fields, canonical constructor, access methods (not getters).
//      records can't extends or implements another class or interfaces.
//      System.nanoTime(): Monotonic, Nanosecond resolution

package com.trading.simulator.events;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public record SymbolEvent
(
    String symbol,
    double lastPrice,
    double currPrice,
    Instant timestamp
) {
    public SymbolEvent(String symbol, double lastPrice, double price)
    {
        this(symbol, lastPrice, price, now());
    }

    private static Instant now()
    {
        return Instant.now();
    }

    // For comparison
    public long epochMillis()
    {
        return timestamp.toEpochMilli();
    }

    // For display (Human readable)
    public String dateTime()
    {
        return FORMATTER.format(timestamp.atZone(ZoneId.systemDefault()));
    }

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
}

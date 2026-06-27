// Stores database-related configuration values
// Can throw IllegalArgumentException

package com.trading.simulator.persistence.config;

import java.util.Objects;

public final class DatabaseConfig
{
    private final String url;
    private final String username;
    private final String password;

    private final int maxPoolSize;
    private final int minIdle;

    public DatabaseConfig(
        String url,
        String username,
        String password,
        int maxPoolSize,
        int minIdle
    )
    {
        // URL validation
        this.url = Objects.requireNonNull(url, "URL can't be null");
        if (this.url.isBlank()) throw new IllegalArgumentException("URL can't be blank");

        // username validation
        this.username = Objects.requireNonNull(username, "username can't be null");
        if (this.username.isBlank()) throw new IllegalArgumentException("username can't be blank");

        // password validation
        // Note: password can be blank
        this.password = Objects.requireNonNull(password, "password can't be null");

        // maxPoolSize, minIdle validation
        if (maxPoolSize <= 0) throw new IllegalArgumentException("Max pool size can't be < 0");
        if (minIdle < 0) throw new IllegalArgumentException("Min idle can't be negative");
        if (minIdle > maxPoolSize) throw new IllegalArgumentException("Min idle can't exceed max pool size");

        this.maxPoolSize = maxPoolSize;
        this.minIdle = minIdle;
    }

    public static DatabaseConfig defaultConfiguration()
    {
        return new DatabaseConfig(
            "jdbc:postgresql://localhost:5432/dbname",
            "",
            "",
            10,
            2
        );
    }

    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    public int getMinIdle() {
        return minIdle;
    }
}

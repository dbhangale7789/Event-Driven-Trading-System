// Make manual JDBC connection each time

package com.trading.simulator.persistence.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class JdbcConnectionProvider implements ConnectionProvider
{
    private final DatabaseConfig config;

    public JdbcConnectionProvider(DatabaseConfig config)
    {
        this.config = config;
    }

    @Override
    public Connection getConnection() throws SQLException
    {
        return DriverManager.getConnection(
            config.getUrl(),
            config.getUsername(),
            config.getPassword()
        );
    }
}

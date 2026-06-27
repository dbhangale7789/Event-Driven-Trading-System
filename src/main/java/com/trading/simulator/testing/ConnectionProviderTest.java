// Testing Connection Provider

package com.trading.simulator.testing;

import java.sql.Connection;
import java.sql.SQLException;

import com.trading.simulator.persistence.config.DatabaseConfig;
import com.trading.simulator.persistence.config.JdbcConnectionProvider;

public class ConnectionProviderTest
{
    public static void main(String[] args) {
        DatabaseConfig databaseConfig = new DatabaseConfig(
            "jdbc:postgresql://localhost:5432/dbname",
            "",
            "",
            10,
            2
        );

        JdbcConnectionProvider jdbcConnectionProvider = new JdbcConnectionProvider(databaseConfig);

        try
        {
            Connection conn = jdbcConnectionProvider.getConnection();
            
            if (conn != null) System.out.println("Connection successful.");
            else System.out.println("Connection unsuccessful.");
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }
}

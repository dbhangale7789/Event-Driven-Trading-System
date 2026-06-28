// Testing simulation row mapper to db

package com.trading.simulator.testing;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.trading.simulator.persistence.config.DatabaseConfig;
import com.trading.simulator.persistence.config.JdbcConnectionProvider;
import com.trading.simulator.persistence.entity.SimulationEntity;
import com.trading.simulator.persistence.mapper.SimulationRowMapper;

public class SimulationRowMapperTest
{
    public static void main(String[] args) {
        DatabaseConfig databaseConfig = new DatabaseConfig(
            "jdbc:postgresql://localhost:5432/tradingdb",
            "postgres",
            "postGres7789",
            10,
            2
        );

        JdbcConnectionProvider jdbcConnectionProvider = new JdbcConnectionProvider(databaseConfig);

        try(
            Connection conn = jdbcConnectionProvider.getConnection();
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM simulations");
        )
        {
            try(
                ResultSet rs = stmt.executeQuery()
            )
            {
                if (!rs.next()) throw new RuntimeException("Simulation not found.");
                SimulationEntity entity = new SimulationRowMapper().map(rs);
                System.out.println(entity);
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        catch (RuntimeException e)
        {
            System.out.println("Runtime Execption");
        }
    }
}

// ConnectionProvider interface to provide connection

package com.trading.simulator.persistence.config;

import java.sql.Connection;
import java.sql.SQLException;

public interface ConnectionProvider {
    Connection getConnection() throws SQLException;
}

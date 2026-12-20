package com.example.framework.testdata;

import com.example.framework.config.ConfigManager;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Lightweight JDBC connection factory. Each operation owns and closes its connection. */
public final class PostgresConnectionFactory {
    private PostgresConnectionFactory() {}

    public static Connection openConnection() throws SQLException {
        String url = required("db.url");
        String username = required("db.username");
        String password = required("db.password");
        return DriverManager.getConnection(url, username, password);
    }

    private static String required(String key) {
        String value = ConfigManager.get(key);
        if (value == null || value.isBlank()) throw new IllegalStateException("Missing configuration: " + key);
        return value;
    }
}

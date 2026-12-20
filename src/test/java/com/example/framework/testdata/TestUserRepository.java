package com.example.framework.testdata;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Reads active test accounts by a stable alias; never logs credential values. */
public final class TestUserRepository {
    public TestUser findActiveByAlias(String alias) {
        String sql = "SELECT id, alias, username, password_value, role FROM test_users "
                + "WHERE alias = ? AND active = TRUE";
        try (Connection connection = PostgresConnectionFactory.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, alias);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) throw new IllegalStateException("No active test user found for alias: " + alias);
                return new TestUser(rs.getLong("id"), rs.getString("alias"),
                        rs.getString("username"), rs.getString("password_value"), rs.getString("role"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load test user from PostgreSQL for alias: " + alias, e);
        }
    }
}

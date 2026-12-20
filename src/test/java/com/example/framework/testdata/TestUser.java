package com.example.framework.testdata;

/** Test-only account loaded from the PostgreSQL test-data repository. */
public record TestUser(long id, String alias, String username, String password, String role) {
    @Override public String toString() {
        return "TestUser{id=" + id + ", alias='" + alias + "', username='" + username
                + "', password='[REDACTED]', role='" + role + "'}";
    }
}

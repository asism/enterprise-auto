package com.example.framework.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Immutable snapshot of one authenticated API test session.
 * The token is intentionally never included in toString().
 */
public final class ApiSession {
    private final String sessionId;
    private final String accessToken;
    private final Instant expiresAt;

    public ApiSession(String accessToken, Instant expiresAt) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new IllegalArgumentException("accessToken must not be blank");
        }
        this.sessionId = UUID.randomUUID().toString();
        this.accessToken = accessToken;
        this.expiresAt = expiresAt;
    }

    public String getSessionId() { return sessionId; }
    public String getAccessToken() { return accessToken; }
    public Instant getExpiresAt() { return expiresAt; }

    public boolean isExpired() {
        return expiresAt == null || !Instant.now().isBefore(expiresAt);
    }

    @Override
    public String toString() {
        return "ApiSession{sessionId='" + sessionId + "', expiresAt=" + expiresAt
                + ", accessToken='[REDACTED]'}";
    }
}

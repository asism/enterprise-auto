package com.example.framework.api;

/**
 * Holds the authenticated API session for the current TestNG worker thread.
 * Always call endSession() in an @AfterMethod(alwaysRun = true).
 */
public final class ApiSessionManager {
    private static final ThreadLocal<ApiSession> SESSION = new ThreadLocal<>();

    private ApiSessionManager() {}

    public static void startSession() {
        endSession();
        SESSION.set(new ApiSession(
                OAuthTokenManager.token(),
                OAuthTokenManager.tokenExpiresAt()));
    }

    public static void startSession(ApiSession session) {
        if (session == null) throw new IllegalArgumentException("session is required");
        endSession();
        SESSION.set(session);
    }

    public static ApiSession currentSession() {
        ApiSession session = SESSION.get();
        if (session == null) {
            throw new IllegalStateException(
                    "No API session for this thread. Extend BaseApiTest or start a session first.");
        }
        return session;
    }

    public static String accessToken() {
        ApiSession session = currentSession();
        // token() applies the configured early-expiry buffer and renews if necessary.
        String validToken = OAuthTokenManager.token();
        if (!validToken.equals(session.getAccessToken()) || session.isExpired()) {
            SESSION.set(new ApiSession(validToken, OAuthTokenManager.tokenExpiresAt()));
        }
        return SESSION.get().getAccessToken();
    }

    public static void endSession() {
        SESSION.remove();
        OAuthTokenManager.clear();
    }
}

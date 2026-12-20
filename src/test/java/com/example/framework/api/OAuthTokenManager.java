package com.example.framework.api;

import com.example.framework.config.ConfigManager;
import io.restassured.response.Response;

import java.time.Instant;

import static io.restassured.RestAssured.given;

/**
 * OAuth 2.0 Client Credentials token provider.
 * Tokens are cached per TestNG worker thread and renewed before expiry.
 *
 * Note: the Client Credentials grant normally obtains a new access token rather
 * than using a refresh_token. Provider-specific refresh grants should be added
 * only when the identity provider explicitly supports them.
 */
public final class OAuthTokenManager {
    private static final ThreadLocal<TokenState> TOKEN = new ThreadLocal<>();
    private static final long EXPIRY_BUFFER_SECONDS =
            Long.parseLong(ConfigManager.get("oauth.expiry.buffer.seconds", "60"));

    private OAuthTokenManager() {}

    public static String token() {
        TokenState cached = TOKEN.get();
        if (cached != null
                && Instant.now().plusSeconds(EXPIRY_BUFFER_SECONDS)
                        .isBefore(cached.expiresAt())) {
            return cached.value();
        }
        return fetchToken();
    }

    public static String forceNewToken() {
        TOKEN.remove();
        return fetchToken();
    }

    public static Instant tokenExpiresAt() {
        TokenState state = TOKEN.get();
        if (state == null) {
            token();
            state = TOKEN.get();
        }
        return state.expiresAt();
    }

    private static String fetchToken() {
        String tokenUrl = ConfigManager.get("oauth.token.url", "");
        String clientId = ConfigManager.get("oauth.client.id", "");
        String clientSecret = ConfigManager.get("oauth.client.secret", "");
        if (tokenUrl.isBlank() || clientId.isBlank() || clientSecret.isBlank()) {
            throw new IllegalStateException(
                    "OAuth configuration is missing. Set OAUTH_TOKEN_URL, "
                    + "OAUTH_CLIENT_ID and OAUTH_CLIENT_SECRET.");
        }

        boolean credentialsInBody =
                ConfigManager.getBoolean("oauth.client.credentials.in.body");
        var request = given()
                .contentType("application/x-www-form-urlencoded")
                .accept("application/json")
                .formParam("grant_type", "client_credentials");

        if (credentialsInBody) {
            request.formParam("client_id", clientId)
                    .formParam("client_secret", clientSecret);
        } else {
            request.auth().preemptive().basic(clientId, clientSecret);
        }

        String scope = ConfigManager.get("oauth.scope", "");
        if (!scope.isBlank()) request.formParam("scope", scope);

        String audience = ConfigManager.get("oauth.audience", "");
        if (!audience.isBlank()) request.formParam("audience", audience);

        Response response = request.post(tokenUrl);
        if (response.statusCode() != 200) {
            // Never print the response body: identity providers may echo sensitive data.
            throw new IllegalStateException(
                    "OAuth token request failed with HTTP " + response.statusCode());
        }

        String value = response.jsonPath().getString("access_token");
        Number expiresIn = response.jsonPath().get("expires_in");
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("OAuth response did not contain access_token");
        }

        long lifetimeSeconds = expiresIn == null ? 300 : expiresIn.longValue();
        if (lifetimeSeconds <= 0) {
            throw new IllegalStateException("OAuth expires_in must be positive");
        }

        Instant expiresAt = Instant.now().plusSeconds(lifetimeSeconds);
        TOKEN.set(new TokenState(value, expiresAt));
        return value;
    }

    public static void clear() {
        TOKEN.remove();
    }

    private record TokenState(String value, Instant expiresAt) {}
}

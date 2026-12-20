package com.example.tests.api;

import com.example.framework.api.ApiClient;
import com.example.framework.api.ApiSessionManager;
import com.example.framework.api.BaseApiTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Optional example. Configure OAuth credentials and oauth.protected.path
 * for your own protected API before running the oauth suite.
 */
public class OAuthProtectedApiTest extends BaseApiTest {
    private final ApiClient api = new ApiClient();

    @Test(groups = {"api", "oauth"})
    public void protectedEndpointAcceptsClientCredentialsToken() {
        String path = System.getProperty("oauth.protected.path",
                System.getenv().getOrDefault("OAUTH_PROTECTED_PATH", "/api/protected"));

        Assert.assertFalse(ApiSessionManager.accessToken().isBlank(),
                "OAuth access token should be available");

        Response response = api.getAuthenticated(path);
        Assert.assertTrue(response.statusCode() >= 200 && response.statusCode() < 300,
                "Protected endpoint returned HTTP " + response.statusCode());
    }
}

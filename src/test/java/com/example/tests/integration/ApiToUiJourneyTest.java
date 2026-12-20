package com.example.tests.integration;

import com.example.framework.api.ApiClient;
import com.example.framework.browser.BaseUiTest;
import com.example.framework.pages.InventoryPage;
import com.example.framework.pages.LoginPage;
import com.example.framework.models.CreatePostRequest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Demonstrates a cross-layer workflow: establish/validate test data via API,
 * then verify the UI is usable. JSONPlaceholder is a mock API and is not
 * connected to SauceDemo; replace both endpoints with your application
 * to create a true shared-entity end-to-end scenario.
 */
public class ApiToUiJourneyTest extends BaseUiTest {
    @Test(groups = {"integration"})
    public void apiSetupThenUiVerification() {
        Response setupResponse = new ApiClient().post(
                "/posts",
                new CreatePostRequest(1, "API setup", "Created before UI test"));

        Assert.assertEquals(setupResponse.statusCode(), 201);

        InventoryPage inventory = new LoginPage()
                .open()
                .username("standard_user")
                .password("secret_sauce")
                .submitValidLogin();

        Assert.assertEquals(inventory.title(), "Products");
    }
}

package com.example.tests.ui;

import com.example.framework.browser.BaseUiTest;
import com.example.framework.pages.InventoryPage;
import com.example.framework.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseUiTest {
    @Test(groups = {"ui", "smoke"})
    public void validUserCanLoginAndAddItemToCart() {
        InventoryPage inventory = new LoginPage()
                .open()
                .username("standard_user")
                .password("secret_sauce")
                .submitValidLogin();

        Assert.assertEquals(inventory.title(), "Products");
        inventory.addFirstItemToCart();
        Assert.assertEquals(inventory.cartCount(), "1");
    }

    @Test(groups = {"ui", "regression"})
    public void invalidUserSeesError() {
        String error = new LoginPage()
                .open()
                .username("invalid_user")
                .password("wrong_password")
                .submitInvalidLogin()
                .errorMessage();

        Assert.assertTrue(error.contains("Username and password do not match"));
    }
}

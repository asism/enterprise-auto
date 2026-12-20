package com.example.framework.pages;

import com.example.framework.config.ConfigManager;
import com.microsoft.playwright.Locator;

public class LoginPage extends BasePage {
    private final Locator username = page.locator("[data-test='username']");
    private final Locator password = page.locator("[data-test='password']");
    private final Locator loginButton = page.locator("[data-test='login-button']");
    private final Locator errorMessage = page.locator("[data-test='error']");

    public LoginPage open() {
        page.navigate(ConfigManager.get("ui.base.url"));
        return this;
    }

    public LoginPage username(String value) {
        fill(username, value);
        return this;
    }

    public LoginPage password(String value) {
        fill(password, value);
        return this;
    }

    public InventoryPage submitValidLogin() {
        click(loginButton);
        return new InventoryPage();
    }

    public LoginPage submitInvalidLogin() {
        click(loginButton);
        return this;
    }

    public String errorMessage() {
        return text(errorMessage);
    }
}

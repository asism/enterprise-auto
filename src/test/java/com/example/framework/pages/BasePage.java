package com.example.framework.pages;

import com.example.framework.browser.BrowserManager;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public abstract class BasePage {
    protected final Page page;

    protected BasePage() {
        this.page = BrowserManager.page();
    }

    protected Locator byTestId(String id) {
        return page.getByTestId(id);
    }

    protected void click(Locator locator) {
        locator.click();
    }

    protected void fill(Locator locator, String value) {
        locator.fill(value);
    }

    protected String text(Locator locator) {
        return locator.innerText();
    }

    protected boolean visible(Locator locator) {
        return locator.isVisible();
    }
}

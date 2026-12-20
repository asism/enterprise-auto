package com.example.framework.pages;

import com.example.framework.components.HeaderComponent;
import com.microsoft.playwright.Locator;

public class InventoryPage extends BasePage {
    private final Locator title = page.locator("[data-test='title']");
    private final HeaderComponent header = new HeaderComponent(page);

    public String title() {
        return text(title);
    }

    public HeaderComponent header() {
        return header;
    }

    public InventoryPage addFirstItemToCart() {
        page.locator("[data-test^='add-to-cart']").first().click();
        return this;
    }

    public String cartCount() {
        return page.locator("[data-test='shopping-cart-badge']").innerText();
    }
}

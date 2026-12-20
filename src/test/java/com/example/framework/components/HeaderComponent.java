package com.example.framework.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Reusable page fragment; compose it into pages rather than duplicating locators. */
public class HeaderComponent {
    private final Locator root;

    public HeaderComponent(Page page) {
        this.root = page.locator("[data-test='header'], header").first();
    }

    public String title() {
        return root.innerText();
    }
}

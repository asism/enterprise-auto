package com.example.tests.ui;

import com.example.framework.browser.BaseUiTest;
import com.example.framework.pages.InventoryPage;
import com.example.framework.pages.LoginPage;
import com.example.framework.testdata.TestUser;
import com.example.framework.testdata.TestUserRepository;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Example: fetch credentials from PostgreSQL, then let the application create its own login session. */
public class DatabaseBackedLoginTest extends BaseUiTest {
    @Test(groups = {"database", "ui"})
    public void databaseUserCanCreateApplicationSession() {
        TestUser user = new TestUserRepository().findActiveByAlias("saucedemo-standard");
        InventoryPage inventory = new LoginPage().open()
                .username(user.username())
                .password(user.password())
                .submitValidLogin();

        Assert.assertEquals(inventory.title(), "Products");
    }
}

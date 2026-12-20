package com.example.framework.context;

import org.testng.ITestContext;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/** Base class that binds TestNG XML tenant parameters to the current worker thread. */
public abstract class TenantAwareTest {
    @BeforeMethod(alwaysRun = true)
    public void initializeTenant(ITestContext testContext) {
        TenantContext.initialize(testContext);
    }

    @AfterMethod(alwaysRun = true)
    public void clearTenant() {
        TenantContext.clear();
    }
}

package com.example.framework.api;

import com.example.framework.context.TenantAwareTest;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/** Base class for OAuth-authenticated API tests; tenant context is initialized first. */
public abstract class BaseApiTest extends TenantAwareTest {
    @BeforeMethod(alwaysRun = true)
    public void createApiSession() {
        ApiSessionManager.startSession();
    }

    @AfterMethod(alwaysRun = true)
    public void destroyApiSession() {
        ApiSessionManager.endSession();
    }
}

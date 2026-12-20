package com.example.framework.browser;

import com.microsoft.playwright.Page;
import com.example.framework.context.TenantAwareTest;
import io.qameta.allure.Allure;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public abstract class BaseUiTest extends TenantAwareTest {
    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser"})
    public void startBrowser(@Optional("") String browser) {
        if (browser != null && !browser.isBlank()) {
            System.setProperty("browser", browser);
        }
        BrowserManager.start();
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser(ITestResult result) {
        boolean failed = result.getStatus() == ITestResult.FAILURE;
        try {
            if (failed) {
                Page page = BrowserManager.page();
                byte[] screenshot = page.screenshot(
                        new Page.ScreenshotOptions().setFullPage(true));
                Allure.addAttachment("Failure screenshot", "image/png",
                        new ByteArrayInputStream(screenshot), ".png");
            }
        } catch (Exception artifactError) {
            System.err.println("Could not capture failure screenshot: "
                    + artifactError.getMessage());
        } finally {
            BrowserManager.stop(failed);
            if (failed) {
                Path trace = Path.of("target", "traces",
                        "trace-" + Thread.currentThread().getId() + ".zip");
                try {
                    if (Files.exists(trace)) {
                        try (var in = Files.newInputStream(trace)) {
                            Allure.addAttachment("Playwright trace", "application/zip",
                                    in, ".zip");
                        }
                    }
                } catch (Exception artifactError) {
                    System.err.println("Could not attach Playwright trace: "
                            + artifactError.getMessage());
                }
            }
        }
    }
}

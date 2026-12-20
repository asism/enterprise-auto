package com.example.framework.browser;

import com.example.framework.config.ConfigManager;
import com.microsoft.playwright.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * One Playwright/browser/context/page stack per TestNG worker thread.
 * A fresh BrowserContext is created for every test method by BaseUiTest.
 */
public final class BrowserManager {
    private static final ThreadLocal<Playwright> PLAYWRIGHT = new ThreadLocal<>();
    private static final ThreadLocal<Browser> BROWSER = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<Page> PAGE = new ThreadLocal<>();
    private static final ThreadLocal<String> SESSION_ID = new ThreadLocal<>();

    private BrowserManager() {}

    public static void start() {
        stop(false);

        Playwright playwright = Playwright.create();
        String browserName = System.getProperty("browser",
                ConfigManager.get("browser", "chromium")).toLowerCase();
        boolean headless = ConfigManager.getBoolean("headless");

        BrowserType.LaunchOptions launchOptions =
                new BrowserType.LaunchOptions().setHeadless(headless);

        Browser browser = switch (browserName) {
            case "firefox" -> playwright.firefox().launch(launchOptions);
            case "webkit" -> playwright.webkit().launch(launchOptions);
            default -> playwright.chromium().launch(launchOptions);
        };

        BrowserContext context = browser.newContext(
                new Browser.NewContextOptions()
                        .setViewportSize(1440, 900)
                        .setIgnoreHTTPSErrors(false));

        context.setDefaultTimeout(ConfigManager.getInt("timeout.ms"));
        context.setDefaultNavigationTimeout(
                ConfigManager.getInt("navigation.timeout.ms"));

        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true));

        Page page = context.newPage();
        PLAYWRIGHT.set(playwright);
        BROWSER.set(browser);
        CONTEXT.set(context);
        PAGE.set(page);
        SESSION_ID.set(UUID.randomUUID().toString());
    }

    public static Page page() {
        Page page = PAGE.get();
        if (page == null) throw new IllegalStateException("Browser not started on this thread");
        return page;
    }

    public static BrowserContext context() {
        BrowserContext context = CONTEXT.get();
        if (context == null) throw new IllegalStateException("Browser context not started");
        return context;
    }

    public static String sessionId() {
        String id = SESSION_ID.get();
        if (id == null) throw new IllegalStateException("UI session not started");
        return id;
    }

    /** Save browser cookies/local storage for an explicitly reusable test identity. */
    public static void saveStorageState(Path destination) {
        try {
            if (destination.getParent() != null) {
                Files.createDirectories(destination.getParent());
            }
            context().storageState(new BrowserContext.StorageStateOptions()
                    .setPath(destination));
        } catch (Exception e) {
            throw new IllegalStateException("Unable to save browser storage state", e);
        }
    }

    public static void stop(boolean keepTrace) {
        try {
            BrowserContext context = CONTEXT.get();
            if (context != null) {
                if (keepTrace) {
                    Path traceDir = Path.of("target", "traces");
                    Files.createDirectories(traceDir);
                    context.tracing().stop(new Tracing.StopOptions()
                            .setPath(traceDir.resolve(
                                    "trace-" + Thread.currentThread().getId() + ".zip")));
                } else {
                    context.tracing().stop();
                }
                context.close();
            }
            Browser browser = BROWSER.get();
            if (browser != null) browser.close();
            Playwright playwright = PLAYWRIGHT.get();
            if (playwright != null) playwright.close();
        } catch (Exception e) {
            System.err.println("Browser cleanup failed: " + e.getMessage());
        } finally {
            PAGE.remove();
            CONTEXT.remove();
            BROWSER.remove();
            PLAYWRIGHT.remove();
            SESSION_ID.remove();
        }
    }
}

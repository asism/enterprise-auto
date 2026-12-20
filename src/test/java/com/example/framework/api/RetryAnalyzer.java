package com.example.framework.api;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * TestNG retry analyzer.
 *
 * Enable/disable with -Dretry.enabled=true|false.
 * Configure retry count with -Dretry.max=1.
 *
 * Use retries only for transient failures and tests that are safe to repeat.
 * Avoid retrying non-idempotent operations unless they have a safe test-data strategy.
 */
public class RetryAnalyzer implements IRetryAnalyzer {
    private final AtomicInteger attempts = new AtomicInteger(0);
    private final int maxRetries;

    public RetryAnalyzer() {
        this.maxRetries = Math.max(0,
                Integer.getInteger("retry.max", 1));
    }

    @Override
    public boolean retry(ITestResult result) {
        boolean enabled = Boolean.parseBoolean(
                System.getProperty("retry.enabled", "true"));

        if (!enabled) {
            return false;
        }

        int attempt = attempts.incrementAndGet();
        if (attempt <= maxRetries) {
            System.err.printf(
                    "RETRY: %s.%s | retry %d of %d | cause: %s%n",
                    result.getTestClass().getName(),
                    result.getMethod().getMethodName(),
                    attempt,
                    maxRetries,
                    result.getThrowable() == null
                            ? "unknown"
                            : result.getThrowable().getClass().getSimpleName());
            return true;
        }

        return false;
    }
}

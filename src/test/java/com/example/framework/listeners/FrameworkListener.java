package com.example.framework.listeners;

import com.example.framework.context.ScenarioContext;
import org.testng.*;

public class FrameworkListener implements ITestListener, ISuiteListener {
    @Override
    public void onTestStart(ITestResult result) {
        ScenarioContext.put("testName", result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ScenarioContext.clear();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.err.println("FAILED: " + result.getName()
                + " | " + result.getThrowable());
        ScenarioContext.clear();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ScenarioContext.clear();
    }

    @Override
    public void onFinish(ITestContext context) {
        ScenarioContext.clear();
    }
}

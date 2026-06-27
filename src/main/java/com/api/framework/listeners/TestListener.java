package com.api.framework.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getMethod().getMethodName();
        log.info("Starting: {}", name);
        ExtentReportManager.createTest(name, result.getMethod().getDescription());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("PASSED: {}", result.getMethod().getMethodName());
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) test.log(Status.PASS, "Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String name = result.getMethod().getMethodName();
        log.error("FAILED: {} — {}", name, result.getThrowable());
        ExtentTest test = ExtentReportManager.getTest();
        if (test == null) test = ExtentReportManager.createTest(name, result.getMethod().getDescription());
        test.log(Status.FAIL, result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String name = result.getMethod().getMethodName();
        log.warn("SKIPPED: {}", name);
        ExtentTest test = ExtentReportManager.getTest();
        if (test == null) test = ExtentReportManager.createTest(name, result.getMethod().getDescription());
        Throwable t = result.getThrowable();
        test.log(Status.SKIP, "Skipped" + (t != null ? ": " + t.getMessage() : ""));
    }
}

package com.homestay.ui.support;

import java.io.File;

import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/** Ghi kết quả từng test vào Extent Report: target/extent-report/index.html (Y5 upload Artifacts). */
public class ExtentExtension implements BeforeEachCallback, TestWatcher {
    private static final ExtentReports EXTENT = new ExtentReports();
    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    static {
        new File("target/extent-report").mkdirs();
        ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-report/index.html");
        spark.config().setDocumentTitle("Homestay - Selenium Report");
        spark.config().setReportName("Kiểm thử giao diện Homestay");
        EXTENT.attachReporter(spark);
        Runtime.getRuntime().addShutdownHook(new Thread(EXTENT::flush));
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        CURRENT.set(EXTENT.createTest(context.getDisplayName()));
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        CURRENT.get().pass("PASS");
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        CURRENT.get().fail(cause);
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        CURRENT.get().skip(cause);
    }
}

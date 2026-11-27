package com.swaglabs.utils;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;

public final class FailureArtifacts {

    private static final Logger LOG = LoggerFactory.getLogger(FailureArtifacts.class);

    private FailureArtifacts() {
    }

    public static void capture(ITestResult result) {
        if (!WebDriverRunner.hasWebDriverStarted()) {
            return;                                  // test failed before a browser opened
        }
        try {
            String name = result.getTestClass().getRealClass().getSimpleName()
                    + "_" + result.getMethod().getMethodName()
                    + "_" + System.currentTimeMillis();

            String savedTo = Selenide.screenshot(name);          // PNG + HTML on disk
            LOG.info("Failure screenshot saved: {}", savedTo);

            byte[] png = Selenide.screenshot(OutputType.BYTES);  // same picture for Allure
            if (png != null) {
                Allure.addAttachment("Screenshot on failure", "image/png", new ByteArrayInputStream(png), ".png");
            }
            Allure.addAttachment("Page URL", "text/plain", WebDriverRunner.url());
            Allure.addAttachment("Page source", "text/html", WebDriverRunner.source(), ".html");
        } catch (RuntimeException e) {
            LOG.warn("Could not capture failure artifacts: {}", e.getMessage());
        }
    }
}
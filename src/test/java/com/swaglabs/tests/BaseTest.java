package com.swaglabs.tests;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import com.swaglabs.config.DriverConfig;
import com.swaglabs.data.TestData;
import com.swaglabs.data.UserType;
import com.swaglabs.pages.InventoryPage;
import com.swaglabs.pages.LoginPage;
import com.swaglabs.utils.AllureEnvironment;
import com.swaglabs.utils.FailureArtifacts;
import io.qameta.allure.selenide.AllureSelenide;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeSuite;

public abstract class BaseTest {

    @BeforeSuite(alwaysRun = true)
    public void configureSuite() {
        DriverConfig.configure();
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide()
                .screenshots(true)          // screenshot on Selenide failure
                .savePageSource(true)
                .includeSelenideSteps(true)); // every click/check becomes a report step
        AllureEnvironment.write();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                FailureArtifacts.capture(result);
            }
        } finally {
            Selenide.closeWebDriver();      // fresh browser for every test
        }
    }

    protected InventoryPage loginAs(UserType type) {
        return new LoginPage().open().loginAs(TestData.user(type)).shouldBeOpened();
    }

    protected InventoryPage loginAsStandardUser() {
        return loginAs(UserType.STANDARD);
    }
}
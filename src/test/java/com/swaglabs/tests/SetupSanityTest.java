package com.swaglabs.tests;

import com.codeborne.selenide.Selenide;
import com.swaglabs.config.DriverConfig;
import com.swaglabs.config.TestConfig;
import com.swaglabs.data.TestData;
import com.swaglabs.data.UserType;
import com.swaglabs.utils.PriceUtils;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static org.testng.Assert.assertEquals;

public class SetupSanityTest {

    @Test(description = "Config and JSON test data load correctly")
    public void testDataLoads() {
        assertEquals(TestConfig.baseUrl(), "https://www.saucedemo.com");
        assertEquals(TestData.user(UserType.STANDARD).username(), "standard_user");
        assertEquals(TestData.user(UserType.LOCKED_OUT).password(), "secret_sauce");
        assertEquals(TestData.catalog().size(), 6);
        assertEquals(TestData.invalidLogins().size(), 4);
        assertEquals(TestData.invalidCheckouts().size(), 4);
        assertEquals(TestData.product("Sauce Labs Backpack").displayPrice(), "$29.99");
        System.out.println("Random customer: " + TestData.randomCustomer());
    }

    @Test(description = "Price parsing and tax are correct")
    public void pricesWork() {
        assertEquals(PriceUtils.parse("Item total: $39.98"), new BigDecimal("39.98"));
        assertEquals(PriceUtils.taxFor(new BigDecimal("39.98")), new BigDecimal("3.20"));
    }

    @Test(description = "Selenide opens the login page with our configuration")
    public void browserOpensLoginPage() {
        DriverConfig.configure();
        try {
            Selenide.open("/");
            $("#login-button").shouldBe(visible);
        } finally {
            Selenide.closeWebDriver();
        }
    }
}
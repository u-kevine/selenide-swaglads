package com.swaglabs.config;

import com.codeborne.selenide.Configuration;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.HashMap;
import java.util.Map;

public final class DriverConfig {

    private DriverConfig() {
    }

    public static void configure() {
        Configuration.baseUrl = TestConfig.baseUrl();
        Configuration.browser = TestConfig.browser();
        Configuration.headless = TestConfig.headless();
        Configuration.browserSize = TestConfig.browserSize();
        Configuration.timeout = TestConfig.timeoutMs();       // automatic wait for every should/click
        Configuration.pageLoadTimeout = 30_000;
        Configuration.screenshots = true;                     // screenshot when a Selenide check fails
        Configuration.savePageSource = true;
        Configuration.reportsFolder = "target/selenide-reports";

        String remote = TestConfig.remoteUrl();
        if (!remote.isBlank()) {
            Configuration.remote = remote;                    // Selenium Grid, used in Docker
        }
        Configuration.browserCapabilities = capabilitiesFor(Configuration.browser);
    }

    private static MutableCapabilities capabilitiesFor(String browser) {
        switch (browser) {
            case "firefox": {
                FirefoxOptions options = new FirefoxOptions();
                options.addPreference("signon.rememberSignons", false);
                return options;
            }
            case "edge": {
                EdgeOptions options = new EdgeOptions();
                options.setExperimentalOption("prefs", passwordManagerOff());
                return options;
            }
            default: {
                ChromeOptions options = new ChromeOptions();
                options.setExperimentalOption("prefs", passwordManagerOff());
                options.addArguments("--disable-notifications",
                        "--disable-search-engine-choice-screen",
                        "--no-sandbox", "--disable-dev-shm-usage");
                return options;
            }
        }
    }

    private static Map<String, Object> passwordManagerOff() {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        return prefs;
    }
}
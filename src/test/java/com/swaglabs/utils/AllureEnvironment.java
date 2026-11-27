package com.swaglabs.utils;

import com.codeborne.selenide.Configuration;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class AllureEnvironment {

    private AllureEnvironment() {
    }

    public static void write() {
        Path dir = Paths.get(System.getProperty("allure.results.directory", "target/allure-results"));
        Properties env = new Properties();
        env.setProperty("Browser", Configuration.browser);
        env.setProperty("Headless", String.valueOf(Configuration.headless));
        env.setProperty("Base URL", Configuration.baseUrl);
        env.setProperty("Execution", Configuration.remote == null ? "local" : "remote: " + Configuration.remote);
        env.setProperty("Java", System.getProperty("java.version"));
        try {
            Files.createDirectories(dir);
            try (OutputStream out = Files.newOutputStream(dir.resolve("environment.properties"))) {
                env.store(out, "Allure environment");
            }
        } catch (IOException e) {
            System.err.println("Could not write Allure environment: " + e.getMessage());
        }
    }
}
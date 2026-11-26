package com.swaglabs.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class TestConfig {

    private static final Properties FILE_PROPS = loadFile();

    private TestConfig() {
    }

    public static String baseUrl()     { return get("baseUrl", "https://www.saucedemo.com"); }
    public static String browser()     { return get("browser", "chrome").toLowerCase(); }
    public static boolean headless()   { return Boolean.parseBoolean(get("headless", "true")); }
    public static String browserSize() { return get("browserSize", "1920x1080"); }
    public static long timeoutMs()     { return Long.parseLong(get("timeout", "8000")); }
    public static String remoteUrl()   { return get("remote", ""); }

    public static String get(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(toEnvName(key));
        }
        if (isBlank(value)) {
            value = FILE_PROPS.getProperty(key);
        }
        return isBlank(value) ? defaultValue : value.trim();
    }

    // "${remote}" appears when Maven had no value; treat it as empty
    private static boolean isBlank(String value) {
        return value == null || value.isBlank() || value.startsWith("${");
    }

    // baseUrl -> BASE_URL
    private static String toEnvName(String key) {
        return key.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase();
    }

    private static Properties loadFile() {
        Properties props = new Properties();
        try (InputStream in = TestConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config.properties", e);
        }
        return props;
    }
}
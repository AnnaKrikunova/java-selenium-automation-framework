package com.hannakrykunova.utils;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.time.Duration;
import java.util.Locale;
import java.util.Properties;

public record ConfigReader(URI baseUrl, String browser, boolean headless, Duration explicitWait,
                           Duration pageLoadTimeout, int windowWidth, int windowHeight) {

    public static ConfigReader load() {
        var defaults = new Properties();
        try (InputStream input = ConfigReader.class.getResourceAsStream("/config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties is missing from the test classpath");
            }
            defaults.load(input);
        } catch (IOException error) {
            throw new IllegalStateException("Could not load config.properties", error);
        }

        return new ConfigReader(
                siteUri(value(defaults, "baseUrl")),
                value(defaults, "browser").toLowerCase(Locale.ROOT),
                switch (value(defaults, "headless").toLowerCase(Locale.ROOT)) {
                    case "true" -> true;
                    case "false" -> false;
                    default -> throw new IllegalArgumentException("headless must be true or false");
                },
                Duration.ofSeconds(positiveInt(defaults, "explicitWait")),
                Duration.ofSeconds(positiveInt(defaults, "pageLoadTimeout")),
                positiveInt(defaults, "windowWidth"),
                positiveInt(defaults, "windowHeight"));
    }

    private static URI siteUri(String value) {
        URI uri = URI.create(value.endsWith("/") ? value : value + "/");
        if (uri.getHost() == null || uri.getUserInfo() != null || uri.getQuery() != null
                || uri.getFragment() != null || !("https".equalsIgnoreCase(uri.getScheme())
                || "http".equalsIgnoreCase(uri.getScheme()))) {
            throw new IllegalArgumentException("baseUrl must be an HTTP(S) site URL without credentials, query or fragment");
        }
        return uri;
    }

    private static String value(Properties defaults, String key) {
        String value = System.getProperty(key, defaults.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing configuration property: " + key);
        }
        return value.trim();
    }

    private static int positiveInt(Properties defaults, String key) {
        try {
            int number = Integer.parseInt(value(defaults, key));
            if (number > 0) {
                return number;
            }
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(key + " must be a positive integer", error);
        }
        throw new IllegalArgumentException(key + " must be a positive integer");
    }
}

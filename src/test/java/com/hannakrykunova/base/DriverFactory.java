package com.hannakrykunova.base;

import com.hannakrykunova.utils.ConfigReader;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.Map;

public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver create(ConfigReader config) {
        WebDriver driver = switch (config.browser()) {
            case "chrome" -> chrome(config);
            case "firefox" -> firefox(config);
            default -> throw new IllegalArgumentException("Unsupported browser: " + config.browser()
                    + ". Use chrome or firefox.");
        };

        try {
            driver.manage().timeouts().pageLoadTimeout(config.pageLoadTimeout());
            driver.manage().window().setSize(new Dimension(config.windowWidth(), config.windowHeight()));
            return driver;
        } catch (RuntimeException | Error failure) {
            try {
                driver.quit();
            } catch (RuntimeException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }

    private static WebDriver chrome(ConfigReader config) {
        var options = new ChromeOptions();
        // Chrome can interrupt checkout with browser-level prompts for the shared demo password.
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_leak_detection", false));
        if (config.headless()) {
            options.addArguments("--headless=new");
        }
        return new ChromeDriver(options);
    }

    private static WebDriver firefox(ConfigReader config) {
        var options = new FirefoxOptions();
        if (config.headless()) {
            options.addArguments("-headless");
        }
        return new FirefoxDriver(options);
    }
}

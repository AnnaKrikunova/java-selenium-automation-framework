package com.hannakrykunova.utils;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public final class ScreenshotUtils {
    private static final Path DIRECTORY = Path.of("target", "screenshots");

    private ScreenshotUtils() {
    }

    public static void capture(WebDriver driver, String caseId) throws IOException {
        byte[] image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        Allure.addAttachment("Failure screenshot", "image/png", new ByteArrayInputStream(image), ".png");

        Files.createDirectories(DIRECTORY);
        String prefix = caseId.replaceAll("[^A-Za-z0-9_-]", "_");
        Files.write(DIRECTORY.resolve(prefix + "-" + UUID.randomUUID() + ".png"), image);
    }
}

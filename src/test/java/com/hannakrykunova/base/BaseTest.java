package com.hannakrykunova.base;

import com.hannakrykunova.extensions.TestFailureExtension;
import com.hannakrykunova.pages.InventoryPage;
import com.hannakrykunova.pages.LoginPage;
import com.hannakrykunova.utils.ConfigReader;
import com.hannakrykunova.utils.TestData;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@TestInstance(TestInstance.Lifecycle.PER_METHOD)
public abstract class BaseTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(BaseTest.class);

    protected ConfigReader config;
    private WebDriver driver;

    @RegisterExtension
    final TestFailureExtension failureEvidence = new TestFailureExtension(() -> driver);

    @BeforeEach
    void startBrowser(TestInfo testInfo) {
        String caseId = testInfo.getDisplayName().split(" ", 2)[0];
        Allure.label("testCaseId", caseId);

        config = ConfigReader.load();
        LOGGER.info("Starting {} with {} (headless={})", testInfo.getDisplayName(),
                config.browser(), config.headless());
        Allure.label("browser", config.browser());
        driver = DriverFactory.create(config);
        var capabilities = ((HasCapabilities) driver).getCapabilities();
        Allure.addAttachment("Browser", "%s %s on %s (headless=%s)".formatted(
                capabilities.getBrowserName(), capabilities.getBrowserVersion(),
                capabilities.getPlatformName(), config.headless()));
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    protected LoginPage loginPage() {
        return new LoginPage(driver, config);
    }

    protected InventoryPage loginAsStandardUser() {
        return loginPage().open().loginAs(TestData.STANDARD_USER, TestData.DEMO_PASSWORD);
    }
}

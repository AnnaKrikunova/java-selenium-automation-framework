package com.hannakrykunova.pages;

import com.hannakrykunova.utils.ConfigReader;
import io.qameta.allure.Allure;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

public final class LoginPage extends BasePage {
    private static final By USERNAME = byTest("username");
    private static final By PASSWORD = byTest("password");
    private static final By LOGIN = byTest("login-button");
    private static final By ERROR = byTest("error");

    public LoginPage(WebDriver driver, ConfigReader config) {
        super(driver, config);
    }

    public LoginPage open() {
        return Allure.step("Open the login page", () -> {
            driver.get(config.baseUrl().toString());
            return awaitLoaded();
        });
    }

    public LoginPage requestProtectedInventory() {
        return Allure.step("Request the inventory URL in a signed-out session", () -> {
            driver.get(config.baseUrl().resolve(InventoryPage.ROUTE).toString());
            return awaitLoaded();
        });
    }

    public InventoryPage loginAs(String username, String password) {
        submit(username, password);
        return new InventoryPage(driver, config).awaitLoaded();
    }

    public void submit(String username, String password) {
        Allure.step("Submit the login form", () -> {
            type(USERNAME, username);
            try {
                type(PASSWORD, password);
            } catch (WebDriverException error) {
                // Remote command diagnostics can include values passed to sendKeys.
                var redacted = new IllegalStateException("Could not enter password (" +
                        error.getClass().getSimpleName() + ")");
                redacted.setStackTrace(error.getStackTrace());
                throw redacted;
            }
            click(LOGIN);
        });
    }

    public String errorMessage() {
        return text(ERROR);
    }

    public boolean isLoginFormVisible() {
        return isVisible(USERNAME) && isVisible(PASSWORD) && isVisible(LOGIN);
    }

    LoginPage awaitLoaded() {
        wait.urlIs(config.baseUrl().toString());
        wait.visible(LOGIN);
        return this;
    }
}

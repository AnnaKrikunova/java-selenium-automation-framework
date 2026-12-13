package com.hannakrykunova.pages;

import com.hannakrykunova.utils.ConfigReader;
import io.qameta.allure.Allure;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public final class CheckoutCompletePage extends BasePage {
    private static final By COMPLETE = byTest("checkout-complete-container");
    private static final By CONFIRMATION = byTest("complete-header");
    private static final By DISPATCH = byTest("complete-text");
    private static final By BACK_HOME = byTest("back-to-products");

    CheckoutCompletePage(WebDriver driver, ConfigReader config) {
        super(driver, config);
    }

    CheckoutCompletePage awaitLoaded() {
        wait.urlIs(config.baseUrl().resolve("checkout-complete.html").toString());
        wait.visible(COMPLETE);
        return this;
    }

    public String confirmation() {
        return text(CONFIRMATION);
    }

    public String dispatchMessage() {
        return text(DISPATCH);
    }

    public InventoryPage backHome() {
        return Allure.step("Return home after checkout", () -> {
            click(BACK_HOME);
            return new InventoryPage(driver, config).awaitLoaded();
        });
    }
}

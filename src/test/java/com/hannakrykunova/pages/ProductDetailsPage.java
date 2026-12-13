package com.hannakrykunova.pages;

import com.hannakrykunova.utils.ConfigReader;
import io.qameta.allure.Allure;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public final class ProductDetailsPage extends BasePage {
    private static final By BACK = byTest("back-to-products");
    private static final By DESCRIPTION = byTest("inventory-item-desc");

    ProductDetailsPage(WebDriver driver, ConfigReader config) {
        super(driver, config);
    }

    ProductDetailsPage awaitLoaded() {
        wait.visible(BACK);
        return this;
    }

    public Item item() {
        return new Item(text(ITEM_NAME), amount(text(ITEM_PRICE)));
    }

    public String description() {
        return text(DESCRIPTION);
    }

    public InventoryPage backToProducts() {
        return Allure.step("Return from product details to inventory", () -> {
            click(BACK);
            return new InventoryPage(driver, config).awaitLoaded();
        });
    }
}

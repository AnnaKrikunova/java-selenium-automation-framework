package com.hannakrykunova.pages;

import com.hannakrykunova.utils.ConfigReader;
import io.qameta.allure.Allure;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public final class CartPage extends BasePage {
    private static final By LIST = byTest("cart-list");
    private static final By REMOVE = By.cssSelector("button[data-test^='remove-']");
    private static final By CONTINUE_SHOPPING = byTest("continue-shopping");
    private static final By CHECKOUT = byTest("checkout");

    CartPage(WebDriver driver, ConfigReader config) {
        super(driver, config);
    }

    CartPage awaitLoaded() {
        wait.urlIs(config.baseUrl().resolve("cart.html").toString());
        wait.visible(LIST);
        return this;
    }

    public List<Item> items() {
        return itemsIn(LIST);
    }

    public void removeProduct(String name) {
        Allure.step("Remove from cart: " + name, () -> {
            var row = wait.visible(LIST).findElements(ITEM).stream()
                    .filter(item -> name.equals(item.findElement(ITEM_NAME).getText()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Product is missing from cart: " + name));
            row.findElement(REMOVE).click();
        });
    }

    public InventoryPage continueShopping() {
        return Allure.step("Continue shopping from the cart", () -> {
            click(CONTINUE_SHOPPING);
            return new InventoryPage(driver, config).awaitLoaded();
        });
    }

    public CheckoutPage checkout() {
        return Allure.step("Start checkout from the cart", () -> {
            click(CHECKOUT);
            return new CheckoutPage(driver, config).awaitInformation();
        });
    }
}

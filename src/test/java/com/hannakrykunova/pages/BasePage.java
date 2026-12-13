package com.hannakrykunova.pages;

import com.hannakrykunova.utils.ConfigReader;
import com.hannakrykunova.utils.WaitUtils;
import io.qameta.allure.Allure;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.regex.Pattern;

public abstract class BasePage {
    protected static final By ITEM = byTest("inventory-item");
    protected static final By ITEM_NAME = byTest("inventory-item-name");
    protected static final By ITEM_PRICE = byTest("inventory-item-price");
    private static final By TITLE = byTest("title");
    private static final By CART_LINK = byTest("shopping-cart-link");
    private static final By CART_BADGE = byTest("shopping-cart-badge");
    private static final Pattern USD_AMOUNT = Pattern.compile("\\$(\\d+\\.\\d{2})");

    protected final WebDriver driver;
    protected final ConfigReader config;
    protected final WaitUtils wait;

    protected BasePage(WebDriver driver, ConfigReader config) {
        this.driver = driver;
        this.config = config;
        this.wait = new WaitUtils(driver, config.explicitWait());
    }

    public String title() {
        return text(TITLE);
    }

    public String currentPath() {
        return URI.create(driver.getCurrentUrl()).getPath();
    }

    public CartPage openCart() {
        return Allure.step("Open the shopping cart", () -> {
            click(CART_LINK);
            return new CartPage(driver, config).awaitLoaded();
        });
    }

    public int cartCount() {
        return Integer.parseInt(text(CART_BADGE));
    }

    public boolean hasCartBadge() {
        return isVisible(CART_BADGE);
    }

    protected void click(By locator) {
        wait.clickable(locator).click();
    }

    protected void type(By locator, String value) {
        WebElement field = wait.visible(locator);
        field.clear();
        if (!value.isEmpty()) {
            field.sendKeys(value);
        }
    }

    protected String text(By locator) {
        return wait.visible(locator).getText();
    }

    protected boolean isVisible(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    protected List<Item> itemsIn(By container) {
        return wait.visible(container).findElements(ITEM).stream().map(BasePage::readItem).toList();
    }

    protected static Item readItem(WebElement card) {
        return new Item(card.findElement(ITEM_NAME).getText(), amount(card.findElement(ITEM_PRICE).getText()));
    }

    protected static BigDecimal amount(String text) {
        var match = USD_AMOUNT.matcher(text);
        if (!match.matches()) {
            throw new IllegalArgumentException("Expected an unsigned USD price: " + text);
        }
        return new BigDecimal(match.group(1));
    }

    protected static By byTest(String value) {
        return By.cssSelector("[data-test='" + value + "']");
    }

    public record Item(String name, BigDecimal price) {
    }
}

package com.hannakrykunova.pages;

import com.hannakrykunova.utils.ConfigReader;
import io.qameta.allure.Allure;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public final class InventoryPage extends BasePage {
    static final String ROUTE = "inventory.html";
    private static final By LIST = byTest("inventory-list");
    private static final By SORT = byTest("product-sort-container");
    private static final By PRODUCT_LINK = By.cssSelector("a[data-test$='-title-link']");
    private static final By ADD = By.cssSelector("button[data-test^='add-to-cart-']");
    private static final By REMOVE = By.cssSelector("button[data-test^='remove-']");
    private static final By IMAGE = By.cssSelector("img[data-test$='-img']");
    private static final By MENU = By.id("react-burger-menu-btn");
    private static final By LOGOUT = byTest("logout-sidebar-link");

    InventoryPage(WebDriver driver, ConfigReader config) {
        super(driver, config);
    }

    InventoryPage awaitLoaded() {
        wait.urlIs(config.baseUrl().resolve(ROUTE).toString());
        wait.visible(LIST);
        return this;
    }

    public List<Item> items() {
        return itemsIn(LIST);
    }

    public Item item(String name) {
        return readItem(card(name));
    }

    public List<String> productNames() {
        return wait.visible(LIST).findElements(ITEM).stream()
                .map(card -> card.findElement(ITEM_NAME).getText())
                .toList();
    }

    public List<ProductCard> productCards() {
        return wait.visible(LIST).findElements(ITEM).stream()
                .map(card -> {
                    Item item = readItem(card);
                    String linkHook = card.findElement(PRODUCT_LINK).getDomAttribute("data-test");
                    By cardLocator = By.cssSelector("[data-test='inventory-item']:has([data-test='" + linkHook + "'])");
                    return new ProductCard(item, hasLoadedImage(cardLocator, item.name()));
                })
                .toList();
    }

    private boolean hasLoadedImage(By cardLocator, String name) {
        var script = (JavascriptExecutor) driver;
        WebElement image = new WebDriverWait(driver, config.explicitWait())
                .withMessage(() -> "Product image did not finish loading for " + name)
                .until(ExpectedConditions.refreshed(browser -> {
                    var images = browser.findElement(cardLocator).findElements(IMAGE);
                    if (images.size() != 1) {
                        return null;
                    }
                    WebElement candidate = images.getFirst();
                    return Boolean.TRUE.equals(script.executeScript("return arguments[0].complete", candidate))
                            ? candidate : null;
                }));
        return image.isDisplayed()
                && Boolean.TRUE.equals(script.executeScript("return arguments[0].naturalWidth > 0", image));
    }

    public void sortBy(SortOrder order) {
        Allure.step("Sort products: " + order, () -> {
            new Select(wait.clickable(SORT)).selectByValue(order.value);
        });
    }

    public ProductDetailsPage openProduct(String name) {
        return Allure.step("Open product: " + name, () -> {
            card(name).findElement(PRODUCT_LINK).click();
            return new ProductDetailsPage(driver, config).awaitLoaded();
        });
    }

    public void addProduct(String name) {
        Allure.step("Add to cart: " + name, () -> {
            card(name).findElement(ADD).click();
        });
    }

    public void removeProduct(String name) {
        Allure.step("Remove from inventory: " + name, () -> {
            card(name).findElement(REMOVE).click();
        });
    }

    public LoginPage logout() {
        return Allure.step("Sign out using the navigation menu", () -> {
            click(MENU);
            click(LOGOUT);
            return new LoginPage(driver, config).awaitLoaded();
        });
    }

    private WebElement card(String name) {
        return wait.visible(LIST).findElements(ITEM).stream()
                .filter(item -> name.equals(item.findElement(ITEM_NAME).getText()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Product is missing from inventory: " + name));
    }

    public record ProductCard(Item item, boolean imageLoaded) {
    }

    public enum SortOrder {
        NAME_ASC("az"), NAME_DESC("za"), PRICE_ASC("lohi"), PRICE_DESC("hilo");

        private final String value;

        SortOrder(String value) {
            this.value = value;
        }
    }
}

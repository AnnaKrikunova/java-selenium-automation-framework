package com.hannakrykunova.pages;

import com.hannakrykunova.utils.ConfigReader;
import io.qameta.allure.Allure;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;
import java.util.List;

public final class CheckoutPage extends BasePage {
    private static final By FIRST_NAME = byTest("firstName");
    private static final By LAST_NAME = byTest("lastName");
    private static final By POSTAL_CODE = byTest("postalCode");
    private static final By ERROR = byTest("error");
    private static final By CONTINUE = byTest("continue");
    private static final By CANCEL = byTest("cancel");
    private static final By REVIEW_LIST = byTest("cart-list");
    private static final By QUANTITY = byTest("item-quantity");
    private static final By SUBTOTAL = byTest("subtotal-label");
    private static final By TAX = byTest("tax-label");
    private static final By TOTAL = byTest("total-label");
    private static final By FINISH = byTest("finish");

    CheckoutPage(WebDriver driver, ConfigReader config) {
        super(driver, config);
    }

    CheckoutPage awaitInformation() {
        wait.urlIs(config.baseUrl().resolve("checkout-step-one.html").toString());
        wait.visible(FIRST_NAME);
        return this;
    }

    public void submitInformation(String first, String last, String postalCode) {
        Allure.step("Submit checkout information", () -> {
            type(FIRST_NAME, first);
            type(LAST_NAME, last);
            type(POSTAL_CODE, postalCode);
            click(CONTINUE);
        });
    }

    public CheckoutPage continueToOverview(String first, String last, String postalCode) {
        submitInformation(first, last, postalCode);
        wait.urlIs(config.baseUrl().resolve("checkout-step-two.html").toString());
        wait.visible(FINISH);
        return this;
    }

    public String errorMessage() {
        return text(ERROR);
    }

    public List<OrderLine> orderLines() {
        return wait.visible(REVIEW_LIST).findElements(ITEM).stream()
                .map(row -> new OrderLine(readItem(row), Integer.parseInt(row.findElement(QUANTITY).getText())))
                .toList();
    }

    public BigDecimal subtotal() {
        return summaryAmount(SUBTOTAL, "Item total: ");
    }

    public BigDecimal tax() {
        return summaryAmount(TAX, "Tax: ");
    }

    public BigDecimal total() {
        return summaryAmount(TOTAL, "Total: ");
    }

    private BigDecimal summaryAmount(By locator, String label) {
        String displayed = text(locator);
        if (!displayed.startsWith(label)) {
            throw new IllegalArgumentException("Expected checkout amount with label '" + label.trim()
                    + "' but found: " + displayed);
        }
        return amount(displayed.substring(label.length()));
    }

    public CartPage cancelInformation() {
        return Allure.step("Cancel checkout on the information step", () -> {
            click(CANCEL);
            return new CartPage(driver, config).awaitLoaded();
        });
    }

    public InventoryPage cancelOverview() {
        return Allure.step("Cancel checkout on the overview step", () -> {
            click(CANCEL);
            return new InventoryPage(driver, config).awaitLoaded();
        });
    }

    public CheckoutCompletePage finish() {
        return Allure.step("Finish the order", () -> {
            click(FINISH);
            return new CheckoutCompletePage(driver, config).awaitLoaded();
        });
    }

    public record OrderLine(Item item, int quantity) {
    }
}

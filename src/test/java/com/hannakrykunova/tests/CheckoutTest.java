package com.hannakrykunova.tests;

import com.hannakrykunova.base.BaseTest;
import com.hannakrykunova.pages.BasePage.Item;
import com.hannakrykunova.pages.CheckoutPage;
import com.hannakrykunova.pages.CheckoutPage.OrderLine;
import com.hannakrykunova.pages.InventoryPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

import static com.hannakrykunova.utils.TestData.BACKPACK;
import static com.hannakrykunova.utils.TestData.BIKE_LIGHT;
import static com.hannakrykunova.utils.TestData.FIRST_NAME;
import static com.hannakrykunova.utils.TestData.LAST_NAME;
import static com.hannakrykunova.utils.TestData.POSTAL_CODE;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Checkout")
@Tag("regression")
class CheckoutTest extends BaseTest {
    private static final BigDecimal DEMO_TAX_RATE = new BigDecimal("0.08");
    private static final String FIRST_NAME_REQUIRED = "Error: First Name is required";
    private InventoryPage inventory;

    @BeforeEach
    void openInventory() {
        inventory = loginAsStandardUser();
    }

    @Test
    @Tag("smoke")
    @Tag("e2e")
    @DisplayName("CHECKOUT-001 Complete checkout with valid information")
    @Story("Place an order")
    @Severity(SeverityLevel.BLOCKER)
    @Description("The end-to-end purchase carries the selected item to the overview and reaches checkout complete.")
    void validCheckoutCarriesItemThroughToCompletion() {
        var expected = inventory.item(BACKPACK);
        var review = overview(startCheckout(BACKPACK));

        assertEquals(List.of(new OrderLine(expected, 1)), review.orderLines(),
                "Checkout overview should show the selected item, unit price and quantity");
        assertEquals("Checkout: Complete!", review.finish().title(), "Finishing checkout should open the completion page");
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(MissingInformation.class)
    @Tag("negative")
    @DisplayName("CHECKOUT-002 through CHECKOUT-005 Required checkout information")
    @Story("Validate required information")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Blank required values show the exact error and keep the user on the information step.")
    void missingInformationBlocksCheckout(MissingInformation scenario) {
        var checkout = startCheckout(BACKPACK);
        checkout.submitInformation(scenario.first, scenario.last, scenario.postalCode);

        assertAll(
                () -> assertEquals(scenario.error, checkout.errorMessage(), "The first missing field should be reported"),
                () -> assertEquals(config.baseUrl().resolve("checkout-step-one.html").getPath(), checkout.currentPath(),
                        "Invalid information should keep the user on checkout step one"));
    }

    @Test
    @DisplayName("CHECKOUT-006 Overview lines and subtotal match selections")
    @Story("Review order pricing")
    @Severity(SeverityLevel.CRITICAL)
    @Description("The overview shows each selected product, its inventory unit price, quantity one and the expected subtotal.")
    void overviewLinesAndSubtotalMatchSelections() {
        var expected = List.of(new OrderLine(inventory.item(BACKPACK), 1),
                new OrderLine(inventory.item(BIKE_LIGHT), 1));
        var expectedSubtotal = expected.stream()
                .map(line -> line.item().price().multiply(BigDecimal.valueOf(line.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var review = overview(startCheckout(BACKPACK, BIKE_LIGHT));

        assertAll(
                () -> assertEquals(expected, review.orderLines().stream()
                                .sorted(Comparator.comparing(line -> line.item().name())).toList(),
                        "The overview should show exactly both selected products, prices and quantities"),
                () -> assertEquals(expectedSubtotal, review.subtotal(),
                        "Item subtotal should equal the sum of the selected product prices"));
    }

    @Test
    @DisplayName("CHECKOUT-007 Total includes rounded demo tax")
    @Story("Review order pricing")
    @Severity(SeverityLevel.CRITICAL)
    @Description("The 8% sample tax rounds to cents and the displayed total includes it.")
    void totalIncludesRoundedTax() {
        var expectedSubtotal = inventory.item(BACKPACK).price().add(inventory.item(BIKE_LIGHT).price());
        var review = overview(startCheckout(BACKPACK, BIKE_LIGHT));
        var expectedTax = expectedSubtotal.multiply(DEMO_TAX_RATE).setScale(2, RoundingMode.HALF_UP);

        assertAll(
                () -> assertEquals(expectedTax, review.tax(), "Tax should be 8% of the selected item prices rounded to cents"),
                () -> assertEquals(expectedSubtotal.add(expectedTax), review.total(),
                        "Total should equal the selected item prices plus their rounded tax"));
    }

    @Test
    @DisplayName("CHECKOUT-008 Cancel returns to the correct page at each step")
    @Story("Cancel checkout")
    @Severity(SeverityLevel.NORMAL)
    @Description("Cancel returns to the cart from information and to inventory from overview, preserving selected items.")
    void cancellationReturnsToTheCorrectPageAndPreservesItems() {
        var expected = List.of(inventory.item(BACKPACK), inventory.item(BIKE_LIGHT));
        var cart = startCheckout(BACKPACK, BIKE_LIGHT).cancelInformation();
        assertAll(
                () -> assertEquals("Your Cart", cart.title(), "Cancelling information should return to the cart"),
                () -> assertEquals(expected, sorted(cart.items()), "Information cancellation should preserve cart items"));

        var returned = overview(cart.checkout()).cancelOverview();
        assertAll(
                () -> assertEquals("Products", returned.title(), "Cancelling checkout overview should return to inventory"),
                () -> assertEquals(expected, sorted(returned.openCart().items()),
                        "Overview cancellation should preserve cart items"));
    }

    @Test
    @Tag("e2e")
    @DisplayName("CHECKOUT-009 Successful order displays confirmation")
    @Story("Confirm the order")
    @Severity(SeverityLevel.CRITICAL)
    @Description("The completed order displays the demo thank-you headline and dispatch acknowledgment.")
    void completionShowsThankYouAndDispatchMessage() {
        var complete = overview(startCheckout(BACKPACK)).finish();

        assertAll(
                () -> assertEquals("Thank you for your order!", complete.confirmation(),
                        "The completion page should thank the user"),
                () -> assertEquals("Your order has been dispatched, and will arrive just as fast as the pony can get there!",
                        complete.dispatchMessage(), "The completion page should acknowledge demo dispatch"));
    }

    @Test
    @Tag("e2e")
    @DisplayName("CHECKOUT-010 Successful order clears the cart")
    @Story("Reset cart after purchase")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Finishing an order removes the cart badge and clears the prior order items after returning home.")
    void successfulOrderClearsCartAfterReturningHome() {
        var returned = overview(startCheckout(BACKPACK)).finish().backHome();

        assertAll(
                () -> assertFalse(returned.hasCartBadge(), "The badge should be absent after completing an order"),
                () -> assertTrue(returned.openCart().items().isEmpty(), "Purchased items should no longer be in the cart"));
    }

    private CheckoutPage startCheckout(String... products) {
        for (String product : products) {
            inventory.addProduct(product);
        }
        return inventory.openCart().checkout();
    }

    private static CheckoutPage overview(CheckoutPage checkout) {
        return checkout.continueToOverview(FIRST_NAME, LAST_NAME, POSTAL_CODE);
    }

    private static List<Item> sorted(List<Item> items) {
        return items.stream().sorted(Comparator.comparing(Item::name)).toList();
    }

    private enum MissingInformation {
        NO_FIRST_NAME("CHECKOUT-002 Empty first name", "", LAST_NAME, POSTAL_CODE, FIRST_NAME_REQUIRED),
        NO_LAST_NAME("CHECKOUT-003 Empty last name", FIRST_NAME, "", POSTAL_CODE, "Error: Last Name is required"),
        NO_POSTAL_CODE("CHECKOUT-004 Empty postal code", FIRST_NAME, LAST_NAME, "", "Error: Postal Code is required"),
        ALL_EMPTY("CHECKOUT-005 All required fields empty", "", "", "", FIRST_NAME_REQUIRED);

        private final String label;
        private final String first;
        private final String last;
        private final String postalCode;
        private final String error;

        MissingInformation(String label, String first, String last, String postalCode, String error) {
            this.label = label;
            this.first = first;
            this.last = last;
            this.postalCode = postalCode;
            this.error = error;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}

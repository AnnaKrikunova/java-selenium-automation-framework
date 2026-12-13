package com.hannakrykunova.tests;

import com.hannakrykunova.base.BaseTest;
import com.hannakrykunova.pages.BasePage.Item;
import com.hannakrykunova.pages.CartPage;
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

import java.util.Comparator;
import java.util.List;

import static com.hannakrykunova.utils.TestData.BACKPACK;
import static com.hannakrykunova.utils.TestData.BIKE_LIGHT;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Shopping cart")
@Tag("regression")
class CartTest extends BaseTest {
    private InventoryPage inventory;

    @BeforeEach
    void openInventory() {
        inventory = loginAsStandardUser();
    }

    @Test
    @Tag("smoke")
    @DisplayName("CART-001 Add one product")
    @Story("Add products")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Adding a single inventory product creates exactly one cart row for that product.")
    void addingOneProductCreatesOneCartRow() {
        inventory.addProduct(BACKPACK);

        assertEquals(List.of(BACKPACK), names(inventory.openCart()), "The cart should contain only the backpack");
    }

    @Test
    @DisplayName("CART-002 Add two distinct products")
    @Story("Add products")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Two different inventory products are both retained as separate cart rows.")
    void addingDistinctProductsKeepsBothRows() {
        addTwoProducts();

        assertEquals(List.of(BACKPACK, BIKE_LIGHT), names(inventory.openCart()),
                "The cart should contain one row for each selected product");
    }

    @Test
    @DisplayName("CART-003 Cart badge transitions through zero, one and two")
    @Story("Show cart quantity")
    @Severity(SeverityLevel.NORMAL)
    @Description("The badge appears at one, increments to two, decrements to one and disappears at zero.")
    void cartBadgeTracksProductCountTransitions() {
        assertFalse(inventory.hasCartBadge(), "An empty cart should start without a badge");
        inventory.addProduct(BACKPACK);
        assertEquals(1, inventory.cartCount(), "Badge should show one after the first addition");
        inventory.addProduct(BIKE_LIGHT);
        assertEquals(2, inventory.cartCount(), "Badge should show two after the second addition");
        inventory.removeProduct(BIKE_LIGHT);
        assertEquals(1, inventory.cartCount(), "Badge should decrement when one item remains");
        inventory.removeProduct(BACKPACK);
        assertFalse(inventory.hasCartBadge(), "Badge should disappear when the last item is removed");
    }

    @Test
    @DisplayName("CART-004 Remove the last product from inventory")
    @Story("Remove products")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Removing the selected product from its inventory card clears the corresponding cart row.")
    void inventoryRemovalClearsCorrespondingCartRow() {
        inventory.addProduct(BACKPACK);
        var cart = inventory.openCart();
        assertEquals(List.of(BACKPACK), names(cart), "The backpack must be in the cart before removal");

        var returned = cart.continueShopping();
        returned.removeProduct(BACKPACK);
        assertTrue(returned.openCart().items().isEmpty(), "Removing the sole product should leave the cart empty");
    }

    @Test
    @DisplayName("CART-005 Remove one of two products from the cart")
    @Story("Remove products")
    @Severity(SeverityLevel.CRITICAL)
    @Description("The cart's Remove action deletes the selected row and preserves the other row.")
    void cartRemovalPreservesTheOtherProduct() {
        addTwoProducts();
        var cart = inventory.openCart();
        assertEquals(List.of(BACKPACK, BIKE_LIGHT), names(cart), "Both selected products must be in the cart before removal");
        cart.removeProduct(BACKPACK);

        assertEquals(List.of(BIKE_LIGHT), names(cart), "Only the bike light should remain after removing the backpack");
    }

    @Test
    @DisplayName("CART-006 Cart names and prices match inventory")
    @Story("Show selected products")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Cart rows display the product names and exact USD amounts shown before adding them.")
    void cartShowsInventoryNamesAndExactPrices() {
        var selected = List.of(inventory.item(BACKPACK), inventory.item(BIKE_LIGHT));
        addTwoProducts();

        assertEquals(selected, inventory.openCart().items().stream().sorted(Comparator.comparing(Item::name)).toList(),
                "The cart should show the same names and prices as inventory for both products");
    }

    @Test
    @DisplayName("CART-007 Cart contents survive page navigation")
    @Story("Preserve cart state")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Leaving a populated cart for inventory and product details preserves its contents on return.")
    void cartContentsSurviveNavigationToProductDetails() {
        inventory.addProduct(BACKPACK);
        var cart = inventory.openCart();
        var before = cart.items();
        assertEquals(1, before.size(), "The cart must contain one item before leaving it");

        var returned = cart.continueShopping().openProduct(BIKE_LIGHT).openCart();

        assertEquals(before, returned.items(), "Product details navigation should preserve the existing cart contents");
    }

    @Test
    @DisplayName("CART-008 Continue Shopping returns to Products")
    @Story("Continue shopping")
    @Severity(SeverityLevel.NORMAL)
    @Description("The Continue Shopping action returns the user from the cart to the Products page.")
    void continueShoppingReturnsToInventory() {
        var returned = inventory.openCart().continueShopping();

        assertEquals("Products", returned.title(), "Continue Shopping should open the Products page");
    }

    @Test
    @DisplayName("CART-009 Empty cart behavior")
    @Story("Inspect an empty cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("A fresh cart has zero item rows and no badge, and still allows opening checkout information.")
    void emptyCartHasNoRowsAndAllowsOpeningCheckout() {
        var cart = inventory.openCart();

        assertAll(
                () -> assertEquals("Your Cart", cart.title(), "A fresh cart should open normally"),
                () -> assertTrue(cart.items().isEmpty(), "A fresh cart should contain zero product rows"),
                () -> assertFalse(cart.hasCartBadge(), "A fresh cart should have no badge"));
        assertEquals("Checkout: Your Information", cart.checkout().title(),
                "SauceDemo allows opening checkout information from an empty cart");
    }

    private void addTwoProducts() {
        inventory.addProduct(BACKPACK);
        inventory.addProduct(BIKE_LIGHT);
    }

    private static List<String> names(CartPage cart) {
        return cart.items().stream().map(Item::name).sorted().toList();
    }
}

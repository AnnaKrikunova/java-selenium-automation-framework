package com.hannakrykunova.tests;

import com.hannakrykunova.base.BaseTest;
import com.hannakrykunova.pages.BasePage.Item;
import com.hannakrykunova.pages.InventoryPage;
import com.hannakrykunova.pages.InventoryPage.SortOrder;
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
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import static com.hannakrykunova.utils.TestData.BACKPACK;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Feature("Product catalogue")
@Tag("regression")
class InventoryTest extends BaseTest {
    private InventoryPage inventory;

    @BeforeEach
    void openInventory() {
        inventory = loginAsStandardUser();
    }

    @Test
    @Tag("smoke")
    @DisplayName("INV-001 Static catalogue displays six product cards")
    @Story("Browse products")
    @Severity(SeverityLevel.CRITICAL)
    @Description("The standard user's Products page displays the six items in the static demo catalogue.")
    void staticCatalogueDisplaysAllProductCards() {
        var names = inventory.productNames();
        assertAll(
                () -> assertEquals("Products", inventory.title(), "Inventory should show the Products title"),
                () -> assertEquals(6, names.size(), "The static demo catalogue should contain six cards"),
                () -> assertEquals(6L, names.stream().distinct().count(), "The six product cards should have distinct names"));
    }

    @Test
    @DisplayName("INV-002 Product cards show names, prices and images")
    @Story("Browse products")
    @Severity(SeverityLevel.NORMAL)
    @Description("Every card has a name, a positive USD price and a visible image that decoded successfully.")
    void cardsShowNamesPricesAndLoadedImages() {
        var cards = inventory.productCards();
        assertTrue(!cards.isEmpty(), "There must be product cards to inspect");

        assertAll("Product card fields", cards.stream().map(card -> () -> assertAll(
                () -> assertTrue(!card.item().name().isBlank(), "Product name should be present"),
                () -> assertTrue(card.item().price().signum() > 0, "Price should be positive for " + card.item().name()),
                () -> assertTrue(card.imageLoaded(), "Image should load for " + card.item().name()))));
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(SortCase.class)
    @DisplayName("INV-003 through INV-006 Product ordering")
    @Story("Sort products")
    @Severity(SeverityLevel.NORMAL)
    @Description("Starting from a different ordering, each option reorders the visible cards without losing products.")
    void sortingChangesVisibleProductOrder(SortCase scenario) {
        inventory.sortBy(scenario.initial);
        var before = inventory.items();
        assertTrue(before.size() > 1, "Sorting requires at least two products");
        inventory.sortBy(scenario.target);

        var actual = inventory.items();
        assertEquals(before.stream().sorted(Comparator.comparing(Item::name)).toList(),
                actual.stream().sorted(Comparator.comparing(Item::name)).toList(),
                "Sorting should preserve every product and price");
        switch (scenario.target) {
            case NAME_ASC -> assertSorted(before, actual, Item::name, Comparator.naturalOrder());
            case NAME_DESC -> assertSorted(before, actual, Item::name, Comparator.reverseOrder());
            case PRICE_ASC -> assertSorted(before, actual, Item::price, Comparator.<BigDecimal>naturalOrder());
            case PRICE_DESC -> assertSorted(before, actual, Item::price, Comparator.<BigDecimal>reverseOrder());
        }
    }

    @Test
    @DisplayName("INV-007 Open a selected product's details")
    @Story("View product details")
    @Severity(SeverityLevel.NORMAL)
    @Description("The backpack's title link opens a details page for that product with a description.")
    void productTitleOpensSelectedDetails() {
        var details = inventory.openProduct(BACKPACK);

        assertAll(
                () -> assertEquals(config.baseUrl().resolve("inventory-item.html").getPath(), details.currentPath(),
                        "Selecting a product should open its details route"),
                () -> assertEquals(BACKPACK, details.item().name(), "Details should belong to the selected backpack"),
                () -> assertTrue(!details.description().isBlank(), "Details should include a description"));
    }

    @Test
    @DisplayName("INV-008 Details match the inventory name and price")
    @Story("View product details")
    @Severity(SeverityLevel.NORMAL)
    @Description("The product name and USD price match the corresponding inventory card.")
    void detailsMatchInventoryNameAndPrice() {
        var expected = inventory.item(BACKPACK);
        var actual = inventory.openProduct(BACKPACK).item();

        assertAll(
                () -> assertEquals(expected.name(), actual.name(), "Product name should match its inventory card"),
                () -> assertEquals(expected.price(), actual.price(), "Product price should match its inventory card"));
    }

    @Test
    @DisplayName("INV-009 Back to products returns to inventory")
    @Story("View product details")
    @Severity(SeverityLevel.NORMAL)
    @Description("The product detail back control restores the Products page with the selected item available.")
    void productBackControlRestoresCatalogue() {
        var returned = inventory.openProduct(BACKPACK).backToProducts();

        assertAll(
                () -> assertEquals("Products", returned.title(), "Back to products should restore the catalogue"),
                () -> assertTrue(returned.items().stream().anyMatch(item -> BACKPACK.equals(item.name())),
                        "The selected product should still be available in the catalogue"));
    }

    private static <T> void assertSorted(List<Item> before, List<Item> actual, Function<Item, T> key,
                                         Comparator<T> order) {
        var initial = before.stream().map(key).toList();
        var expected = initial.stream().sorted(order).toList();
        var observed = actual.stream().map(key).toList();

        assertTrue(!expected.equals(initial), "The starting order must differ from the desired order");
        assertEquals(expected, observed, "Product values should appear in the selected sort order");
    }

    private enum SortCase {
        AZ("INV-003 Name A to Z", SortOrder.NAME_DESC, SortOrder.NAME_ASC),
        ZA("INV-004 Name Z to A", SortOrder.NAME_ASC, SortOrder.NAME_DESC),
        LOW_HIGH("INV-005 Price low to high", SortOrder.PRICE_DESC, SortOrder.PRICE_ASC),
        HIGH_LOW("INV-006 Price high to low", SortOrder.PRICE_ASC, SortOrder.PRICE_DESC);

        private final String label;
        private final SortOrder initial;
        private final SortOrder target;

        SortCase(String label, SortOrder initial, SortOrder target) {
            this.label = label;
            this.initial = initial;
            this.target = target;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}

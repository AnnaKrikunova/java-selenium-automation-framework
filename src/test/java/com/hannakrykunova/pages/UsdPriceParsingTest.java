package com.hannakrykunova.pages;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UsdPriceParsingTest {
    @Test
    void readsAnUnsignedDollarAmountWithExactCents() {
        Assertions.assertEquals(new BigDecimal("29.90"), BasePage.amount("$29.90"));
    }

    @Test
    void rejectsSignsAndMalformedPriceText() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> BasePage.amount("-$29.99")),
                () -> assertThrows(IllegalArgumentException.class, () -> BasePage.amount("EUR $29.99")),
                () -> assertThrows(IllegalArgumentException.class, () -> BasePage.amount("$29.9")),
                () -> assertThrows(IllegalArgumentException.class, () -> BasePage.amount("$29.99 USD")));
    }
}

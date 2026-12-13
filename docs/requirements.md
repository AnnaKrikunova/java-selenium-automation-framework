# SauceDemo portfolio requirements

Version 1.1 · Hanna Krykunova · 2026-12-13

This portfolio requirements document describes the browser-visible behavior used as the test oracle. Sauce Labs maintains the [public demo and sample application source](https://github.com/saucelabs/sample-app-web). This document is an independent QA artifact and has no status as an official SauceDemo PRD.

The baseline uses the standard demo user on the static desktop catalogue and the locked demo user for one rejection case. Acceptance criteria reflect a live Chrome probe and the scope defined in the [test plan](test-plan.md).

## Authentication

| Requirement | Description | Acceptance criteria |
| --- | --- | --- |
| REQ-AUTH-01 | Sign in with valid demo credentials | The standard demo account sees Products at the inventory route. |
| REQ-AUTH-02 | Reject invalid or missing credentials | Invalid credentials show the mismatch error. Empty fields show the first required-field error, in username then password order. The login form remains available. |
| REQ-AUTH-03 | Reject locked-out accounts | The locked demo account stays on login and sees the locked-out error. |
| REQ-AUTH-04 | Sign out | Logout returns the user to the login route and form. A new request for inventory in the same browser is denied. |
| REQ-AUTH-05 | Protect direct inventory access | A signed-out request for the inventory URL redirects to login and shows an access error naming the route. |

## Inventory

| Requirement | Description | Acceptance criteria |
| --- | --- | --- |
| REQ-INV-01 | Display the static catalogue | Products shows the six standard demo cards with distinct, nonblank names. Each card has a positive USD price and its own visible product image that loads. |
| REQ-INV-02 | Sort catalogue products | Name A–Z, name Z–A, price ascending and price descending order the visible values and preserve the catalogue items and prices. |
| REQ-INV-03 | Show selected product details | A title link opens the selected product, with a description and the same name and price as its card. |
| REQ-INV-04 | Return to the catalogue | Back to products restores Products and the selected item remains available. |

## Shopping cart

| Requirement | Description | Acceptance criteria |
| --- | --- | --- |
| REQ-CART-01 | Add and display selected products | Adding one or two distinct products shows one row per selection with the names and prices shown in inventory. |
| REQ-CART-02 | Show quantity on the cart badge | The badge shows the selected item count through the 0 → 1 → 2 → 1 → 0 transition and is absent at zero. |
| REQ-CART-03 | Remove selected products | Removing from inventory clears the previously confirmed cart row. Removing one of two confirmed selections from the cart preserves the other row. |
| REQ-CART-04 | Preserve the cart during navigation | Continue Shopping returns to Products. Cart contents survive navigation through inventory and product details in the same session. |
| REQ-CART-05 | Show and navigate from an empty cart | The cart displays zero product rows and no badge. Checkout opens the information step even at zero items. |

## Checkout

| Requirement | Description | Acceptance criteria |
| --- | --- | --- |
| REQ-CHECKOUT-01 | Complete a demo order | Valid synthetic information opens the overview with the selected item, unit price and quantity. Finish opens the completion page. |
| REQ-CHECKOUT-02 | Require checkout information | Blank first name, last name or postal code blocks progression. The first missing field is reported in that order. |
| REQ-CHECKOUT-03 | Display correct review lines and amounts | Overview shows one line for each selected product at its inventory unit price and quantity one. Item total equals the sum of selected unit prices multiplied by quantity. The demo tax is 8% rounded to cents and the total equals subtotal plus tax. |
| REQ-CHECKOUT-04 | Cancel from either checkout step | Cancel on information opens the cart. Cancel on overview opens Products. Selected items are preserved in both cases. |
| REQ-CHECKOUT-05 | Confirm the order | The completion page displays a thank-you headline and demo dispatch acknowledgment. |
| REQ-CHECKOUT-06 | Reset the cart after completion | Returning home after Finish leaves no cart badge and no item rows when the cart reopens. |

## Change history

| Version | Date | Change |
| --- | --- | --- |
| 1.0 | 2026-12-13 | Initial portfolio baseline for authentication, static inventory, cart and checkout. |
| 1.1 | 2026-12-13 | Strengthened logout, catalogue, cart removal and checkout review acceptance criteria. |

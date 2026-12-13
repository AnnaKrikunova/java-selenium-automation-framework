# Automated test cases

Every row represents one JUnit invocation per full suite run. All cases are implemented and belong to regression. Parameter sets share a Java method and retain distinct display names and Allure case labels. Priorities are P1 for core access, purchase, data and pricing risks, and P2 for supporting behaviors.

Standard and locked credentials come from the public demo login screen. Products used by name are Sauce Labs Backpack and Sauce Labs Bike Light. Valid checkout data uses synthetic values Avery, Tester and 12345. Paths are relative to the configured SauceDemo site root.

## Authentication

| ID | Title | Preconditions | Data | Steps | Expected result | Priority | Type | Status |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| AUTH-001 | Standard user signs in | Fresh signed-out browser | Standard demo credentials | Open login and submit valid credentials. | Inventory URL and Products title. | P1 | Smoke | Automated |
| AUTH-002 | Reject invalid password | Fresh signed-out browser | Standard username and invalid password | Open login and submit the credentials. | Login URL and form remain visible. Error E1. | P1 | Negative · parameterized | Automated |
| AUTH-003 | Reject invalid username | Fresh signed-out browser | Unknown username and public demo password | Open login and submit the credentials. | Login URL and form remain visible. Error E1. | P1 | Negative · parameterized | Automated |
| AUTH-004 | Require username | Fresh signed-out browser | Empty username and public demo password | Submit login with the username blank. | Login URL and form remain visible. Error E2. | P1 | Negative · boundary · parameterized | Automated |
| AUTH-005 | Require password | Fresh signed-out browser | Standard username and empty password | Submit login with the password blank. | Login URL and form remain visible. Error E3. | P1 | Negative · boundary · parameterized | Automated |
| AUTH-006 | Require credentials | Fresh signed-out browser | Both fields empty | Submit the empty login form. | Login URL and form remain visible. Error E2 appears first. | P1 | Negative · boundary · parameterized | Automated |
| AUTH-007 | Reject locked account | Fresh signed-out browser | Locked demo user and public demo password | Submit the locked account credentials. | Login URL and form remain visible. Error E4. | P1 | Negative · state · parameterized | Automated |
| AUTH-008 | Log out | Fresh signed-out browser | Standard demo credentials | Sign in, open the menu, select Logout and request inventory again in the same browser. | Login URL and visible login form after logout. The new inventory request redirects to login and displays E5. | P1 | State transition | Automated |
| AUTH-009 | Block direct inventory access | Fresh signed-out browser | Inventory URL | Request the inventory URL in a fresh browser. | Redirect to login with a visible form and error E5. | P1 | Negative · state | Automated |

## Inventory

| ID | Title | Preconditions | Data | Steps | Expected result | Priority | Type | Status |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| INV-001 | Display the static catalogue | Standard user in Products | Static demo catalogue | Read the Products title and product card names. | Products title and six product cards with distinct names. | P1 | Smoke | Automated |
| INV-002 | Show names, prices and loaded images | Standard user in Products | All product cards | Read each name and price, then check the corresponding image. | Every card has a nonblank name, positive USD price and a visible image with nonzero natural width. | P2 | Positive | Automated |
| INV-003 | Sort names A to Z | Standard user in Products | Name Z–A → A–Z | Start in Z–A, select A–Z and read all cards. | Same products and prices in ascending name order, different from the starting order. | P2 | Data-driven | Automated |
| INV-004 | Sort names Z to A | Standard user in Products | Name A–Z → Z–A | Start in A–Z, select Z–A and read all cards. | Same products and prices in descending name order, different from the starting order. | P2 | Data-driven | Automated |
| INV-005 | Sort prices low to high | Standard user in Products | Price high–low → low–high | Start high to low, select low to high and read all cards. | Same products and prices in ascending numeric order, different from the starting order. Ties may appear in either order. | P2 | Data-driven | Automated |
| INV-006 | Sort prices high to low | Standard user in Products | Price low–high → high–low | Start low to high, select high to low and read all cards. | Same products and prices in descending numeric order, different from the starting order. Ties may appear in either order. | P2 | Data-driven | Automated |
| INV-007 | Open product details | Standard user in Products | Backpack | Click the backpack title. | Product details route shows the backpack name and a nonblank description. | P2 | Positive | Automated |
| INV-008 | Match details to inventory | Standard user in Products | Backpack | Read its card name and price and open its details. | Details show the same name and exact USD amount. | P2 | Consistency | Automated |
| INV-009 | Return from details | Standard user in Products | Backpack | Open its details and select Back to products. | Products title and backpack available in inventory. | P2 | State transition | Automated |

## Shopping cart

| ID | Title | Preconditions | Data | Steps | Expected result | Priority | Type | Status |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| CART-001 | Add one product | Standard user in Products with an empty cart | Backpack | Add the product in inventory and open the cart. | Exactly one cart row named Sauce Labs Backpack. | P1 | Smoke · boundary | Automated |
| CART-002 | Add multiple products | Standard user in Products with an empty cart | Backpack and bike light | Add both products and open the cart. | Exactly one row per selected product. | P1 | Positive | Automated |
| CART-003 | Track the cart badge | Standard user in Products with an empty cart | Backpack and bike light | Check badge, add each product and remove each product while reading the badge at every step. | Badge is absent, then 1, 2, 1, then absent again. | P2 | Boundary · state transition | Automated |
| CART-004 | Remove a product from inventory | Standard user in Products with an empty cart | Backpack | Add the backpack and confirm it is the sole cart item. Return to inventory, remove it and reopen the cart. | The previously selected backpack is gone and the cart is empty. | P1 | State transition | Automated |
| CART-005 | Remove one product from cart | Standard user in Products with an empty cart | Backpack and bike light | Add both, open the cart, confirm both rows and remove the backpack. | Only the bike light remains. | P1 | State transition | Automated |
| CART-006 | Match cart names and prices | Standard user in Products with an empty cart | Backpack and bike light | Read both inventory names and prices, add both and inspect cart rows. | Both names and exact USD amounts match inventory. | P1 | Consistency | Automated |
| CART-007 | Preserve the cart during navigation | Standard user in Products with an empty cart | Backpack and bike light details | Add backpack, read cart, continue shopping, open bike light details and reopen cart. | The same cart row and price are present. | P1 | State transition | Automated |
| CART-008 | Continue shopping | Standard user in Products with an empty cart | Empty cart | Open cart and choose Continue Shopping. | Products title appears. | P2 | State transition | Automated |
| CART-009 | Observe empty cart behavior | Standard user in Products with an empty cart | Zero selected products | Open fresh cart, check rows and badge, then choose Checkout. | Your Cart has zero rows and no badge. Checkout: Your Information opens. | P2 | Boundary · state | Automated |

## Checkout

| ID | Title | Preconditions | Data | Steps | Expected result | Priority | Type | Status |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| CHECKOUT-001 | Complete a valid checkout | Standard user in Products with an empty cart | Backpack and valid checkout data | Add backpack, start checkout, submit data, compare overview item to inventory and select Finish. | Overview contains the chosen item, its unit price and quantity one. Checkout: Complete! opens. | P1 | Smoke · E2E | Automated |
| CHECKOUT-002 | Require first name | Standard user in Products with an empty cart | Backpack and blank first name | Start checkout and submit valid last name and postal code with first name blank. | Remain on the information URL with error E6. | P1 | Negative · boundary · parameterized | Automated |
| CHECKOUT-003 | Require last name | Standard user in Products with an empty cart | Backpack and blank last name | Start checkout and submit valid first name and postal code with last name blank. | Remain on the information URL with error E7. | P1 | Negative · boundary · parameterized | Automated |
| CHECKOUT-004 | Require postal code | Standard user in Products with an empty cart | Backpack and blank postal code | Start checkout and submit valid first and last names with postal code blank. | Remain on the information URL with error E8. | P1 | Negative · boundary · parameterized | Automated |
| CHECKOUT-005 | Require all mandatory information | Standard user in Products with an empty cart | Backpack and all fields blank | Start checkout and submit the empty information form. | Remain on the information URL with E6 as the first error. | P1 | Negative · boundary · parameterized | Automated |
| CHECKOUT-006 | Verify order lines and subtotal | Standard user in Products with an empty cart | Backpack and bike light | Capture both inventory products and prices, add both, submit valid checkout data and read the overview lines and Item total. | Exactly two selected lines appear with their original unit prices and quantity one. Subtotal equals the expected line amounts. | P1 | Pricing | Automated |
| CHECKOUT-007 | Include rounded tax | Standard user in Products with an empty cart | Backpack and bike light | Capture both inventory prices, add both, open overview and read tax and total. | Tax is 8% of the independently calculated subtotal rounded half up to cents. Total equals that subtotal plus tax. | P1 | Pricing | Automated |
| CHECKOUT-008 | Cancel checkout | Standard user in Products with an empty cart | Backpack and bike light | Cancel information, inspect cart, restart checkout, open overview and cancel again. Reopen cart from Products. | Information returns to Your Cart and overview to Products. Both products and prices are retained after each cancel. | P2 | State transition | Automated |
| CHECKOUT-009 | Show successful order confirmation | Standard user in Products with an empty cart | Backpack and valid checkout data | Place an order and read the completion headline and dispatch text. | Thank-you headline and the demo pony delivery acknowledgment appear. | P1 | E2E | Automated |
| CHECKOUT-010 | Clear cart after completing an order | Standard user in Products with an empty cart | Backpack and valid checkout data | Place the order, choose Back Home and open the cart. | Badge is absent and cart has zero rows. | P1 | E2E · state transition | Automated |

## Exact validation messages

| Reference | UI text |
| --- | --- |
| E1 | `Epic sadface: Username and password do not match any user in this service` |
| E2 | `Epic sadface: Username is required` |
| E3 | `Epic sadface: Password is required` |
| E4 | `Epic sadface: Sorry, this user has been locked out.` |
| E5 | `Epic sadface: You can only access '/inventory.html' when you are logged in.` |
| E6 | `Error: First Name is required` |
| E7 | `Error: Last Name is required` |
| E8 | `Error: Postal Code is required` |

CHECKOUT-009 also verifies the exact dispatch message displayed with the confirmation.

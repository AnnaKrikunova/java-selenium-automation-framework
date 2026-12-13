# Requirements traceability matrix

[Requirements v1.1](requirements.md) · [Automated test cases](test-cases.md)

**Implemented requirement coverage** is **20/20 (100%)**. The numerator counts requirements whose mapped cases are all implemented. The denominator counts the requirement IDs in the portfolio baseline. This is a traceability measure for the defined black-box scope. Execution status comes from Surefire and Allure for each run.

The matrix maps 37 cases to four Java test classes. Rows with multiple methods list them in the same order as the mapped cases. A parameterized method can implement several case IDs.

| Requirement | Description | Test cases | Test class | Test methods | Priority | Coverage |
| --- | --- | --- | --- | --- | --- | --- |
| REQ-AUTH-01 | Sign in with valid demo credentials | AUTH-001 | `LoginTest` | `standardUserReachesInventory` | P1 | Automated |
| REQ-AUTH-02 | Reject invalid or missing credentials | AUTH-002, AUTH-003, AUTH-004, AUTH-005, AUTH-006 | `LoginTest` | `rejectedCredentialsShowExpectedError` | P1 | Automated |
| REQ-AUTH-03 | Reject locked-out accounts | AUTH-007 | `LoginTest` | `rejectedCredentialsShowExpectedError` | P1 | Automated |
| REQ-AUTH-04 | Sign out | AUTH-008 | `LoginTest` | `logoutEndsInventoryAccessInTheSameSession` | P1 | Automated |
| REQ-AUTH-05 | Protect direct inventory access | AUTH-009 | `LoginTest` | `unauthenticatedInventoryRequestRedirectsToLogin` | P1 | Automated |
| REQ-INV-01 | Display the static catalogue | INV-001, INV-002 | `InventoryTest` | `staticCatalogueDisplaysAllProductCards`<br>`cardsShowNamesPricesAndLoadedImages` | P1 | Automated |
| REQ-INV-02 | Sort catalogue products | INV-003, INV-004, INV-005, INV-006 | `InventoryTest` | `sortingChangesVisibleProductOrder` | P2 | Automated |
| REQ-INV-03 | Show selected product details | INV-007, INV-008 | `InventoryTest` | `productTitleOpensSelectedDetails`<br>`detailsMatchInventoryNameAndPrice` | P2 | Automated |
| REQ-INV-04 | Return to the catalogue | INV-009 | `InventoryTest` | `productBackControlRestoresCatalogue` | P2 | Automated |
| REQ-CART-01 | Add and display selected products | CART-001, CART-002, CART-006 | `CartTest` | `addingOneProductCreatesOneCartRow`<br>`addingDistinctProductsKeepsBothRows`<br>`cartShowsInventoryNamesAndExactPrices` | P1 | Automated |
| REQ-CART-02 | Show quantity on the cart badge | CART-003 | `CartTest` | `cartBadgeTracksProductCountTransitions` | P2 | Automated |
| REQ-CART-03 | Remove selected products | CART-004, CART-005 | `CartTest` | `inventoryRemovalClearsCorrespondingCartRow`<br>`cartRemovalPreservesTheOtherProduct` | P1 | Automated |
| REQ-CART-04 | Preserve the cart during navigation | CART-007, CART-008 | `CartTest` | `cartContentsSurviveNavigationToProductDetails`<br>`continueShoppingReturnsToInventory` | P1 | Automated |
| REQ-CART-05 | Show and navigate from an empty cart | CART-009 | `CartTest` | `emptyCartHasNoRowsAndAllowsOpeningCheckout` | P2 | Automated |
| REQ-CHECKOUT-01 | Complete a demo order | CHECKOUT-001 | `CheckoutTest` | `validCheckoutCarriesItemThroughToCompletion` | P1 | Automated |
| REQ-CHECKOUT-02 | Require checkout information | CHECKOUT-002, CHECKOUT-003, CHECKOUT-004, CHECKOUT-005 | `CheckoutTest` | `missingInformationBlocksCheckout` | P1 | Automated |
| REQ-CHECKOUT-03 | Display correct review lines and amounts | CHECKOUT-006, CHECKOUT-007 | `CheckoutTest` | `overviewLinesAndSubtotalMatchSelections`<br>`totalIncludesRoundedTax` | P1 | Automated |
| REQ-CHECKOUT-04 | Cancel from either checkout step | CHECKOUT-008 | `CheckoutTest` | `cancellationReturnsToTheCorrectPageAndPreservesItems` | P2 | Automated |
| REQ-CHECKOUT-05 | Confirm the order | CHECKOUT-009 | `CheckoutTest` | `completionShowsThankYouAndDispatchMessage` | P1 | Automated |
| REQ-CHECKOUT-06 | Reset the cart after completion | CHECKOUT-010 | `CheckoutTest` | `successfulOrderClearsCartAfterReturningHome` | P1 | Automated |

# SauceDemo test plan

Version 1.0 · Hanna Krykunova

## Overview and objectives

This portfolio exercises the desktop UI of [SauceDemo](https://www.saucedemo.com/), a public sample storefront. The suite checks that a standard user can sign in, find products, manage selections and complete a simulated order. It also covers the input errors, state transitions and pricing calculations that could block or mislead a shopper.

## Scope and environment

| In scope | Out of scope |
| --- | --- |
| Standard and locked demo accounts, sign-in validation, logout and direct inventory access when signed out | Other demo personas, account administration and testing other protected routes |
| Static Products catalogue, four sorts, product details and return navigation | Dynamic catalogue, PDF order export, external links and visual baselines |
| Cart contents, badge, removal, navigation and entry into checkout from an empty cart | Empty-order completion, concurrent tabs and cart persistence across separate sessions |
| Checkout required fields, review amounts, cancel destinations, confirmation and cart reset | Real payments, fulfillment, API and database checks, load testing, accessibility audits and mobile browsers |

Run on Java 21 and Maven with Chrome or Firefox at a nominal 1440 × 1000 window. The default local run is headed. CI uses both browsers headlessly on Ubuntu 24.04. Each invocation uses a fresh browser profile, public demo credentials and synthetic checkout data. The site, Maven Central and browser provisioning resources require network access on first use or when cached versions change.

## Strategy

| Technique | Application |
| --- | --- |
| Positive | Successful sign-in, catalogue browsing, selected cart items and a complete demo purchase |
| Negative and equivalence partitioning | Valid, invalid, empty and locked login partitions. Blank versus nonblank required checkout fields. |
| Boundary value analysis | Zero-length values and the zero-to-one cart transition, including return to zero |
| State transition | Signed-in to signed-out, add and remove transitions, checkout cancel, complete and cart reset |
| Data-driven | Separate IDs and independent invocations for credentials, sorting and checkout validation |
| Smoke | AUTH-001, INV-001, CART-001 and CHECKOUT-001 cover the critical user path at four entry points. |
| Regression | All 37 documented cases, including smoke. The negative and e2e tags select subsets independently. |
| End-to-end | Navigate through inventory, cart and checkout to complete a demo purchase and inspect its final state. |
| Risk-based | Prioritize account access, preservation of selected items, pricing and successful order completion. |

Page Objects own locators and interactions. Tests assert visible outcomes using values captured before navigation where appropriate, such as inventory prices before checkout. Each sorting case first selects a different ordering to reduce false positives. Monetary comparisons use `BigDecimal` and the observed sample tax model.

## Risk assessment

| Risk | Impact | Test response |
| --- | --- | --- |
| Valid users cannot sign in or unsigned sessions can reach inventory | High | P1 smoke and direct-route rejection |
| Cart loses, duplicates or misprices items | High | Check exact membership, retained contents and price comparisons |
| Overview math or order completion regresses | High | Independently calculate subtotal, tax and total. Exercise a full order in smoke. |
| A public deployment changes fixtures or UI markup | Medium | Prefer stable DOM attributes. Investigate changes against live behavior and preserve failure evidence. |
| Browser and driver versions drift | Medium | Exercise both browsers, use Selenium Manager and review the versions attached to test results. |
| Third-party font or image requests fail | Medium | Check actual product image rendering and use screenshots to distinguish asset failures from browser or network errors. |

## Entry and exit criteria

Entry requires Java 21, Maven, an installed target browser or a provisionable browser environment, network reachability and a reviewable requirements baseline. Confirm browser and driver initialization before interpreting failures as application defects.

Exit requires a successful smoke run and complete Chrome and Firefox regression runs for the intended environment. Review the Surefire counts, investigate each failure or skipped case, and record unresolved infrastructure or product issues with supporting evidence. Review the [traceability matrix](coverage-matrix.md) whenever scope changes.

## Execution and reporting

1. Run the smoke group before broad regression using the commands in the [README](../README.md#run-the-tests).
2. Run regression once per browser. Collect that browser's artifacts before another `mvn clean` in the same checkout.
3. Review Surefire XML for counts and Allure for case IDs, steps, browser metadata and failure evidence.
4. For failures with a live session, use the screenshot, URL and error details to reproduce the outcome. Record confirmed defects using the [bug report template](bug-report-template.md).

## Known limitations

This suite observes public UI behavior and measures requirements traceability. Network interruptions or changes to the public app can affect results. The static catalogue count, UI copy and 8% tax model reflect the checked baseline. SauceDemo allows users to enter checkout from an empty cart, which CART-009 documents. The framework covers that entry point without placing an empty order.

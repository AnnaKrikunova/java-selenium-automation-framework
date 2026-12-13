# SauceDemo Java Selenium QA Automation Framework

![Java 21](https://img.shields.io/badge/Java-21-E76F00)
![Selenium 4](https://img.shields.io/badge/Selenium-WebDriver%204-43B02A)
![JUnit 5](https://img.shields.io/badge/JUnit-5-25A162)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36)
![Allure Report](https://img.shields.io/badge/Reports-Allure-7454CF)
![GitHub Actions](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF)

**Author: Hanna Krykunova**

A QA automation portfolio for [SauceDemo](https://www.saucedemo.com/), a public sample storefront. The suite covers sign-in, catalogue browsing and sorting, cart behavior and simulated checkout. It demonstrates how to turn browser-observed behavior into documented requirements, independent UI tests and reviewable execution evidence.

## Coverage

| Area | Cases | What the tests exercise |
| --- | ---: | --- |
| Authentication | 9 | Valid login, credential partitions, required-field errors, locked account, logout and direct inventory access when signed out |
| Inventory | 9 | Catalogue cards, loaded images, four actual sort orders, details consistency and return navigation |
| Shopping cart | 9 | Selection, badge transitions, removal from inventory and cart, prices, same-session persistence and empty-cart behavior |
| Checkout | 10 | Order completion, field validation, subtotal, tax, both cancel destinations, confirmation and post-order cart reset |
| **Total** | **37** | **23 individual tests and 14 invocations across 3 parameterized methods** |

Two additional browser-free tests check the USD price parser and run with the unfiltered Maven suite. All 20 requirements in the portfolio baseline map to implemented UI tests. That figure measures requirements traceability. See the [coverage matrix](docs/coverage-matrix.md) for mappings and use the reports for execution results.

The suite uses equivalence partitions for accepted, unknown and locked accounts, blank-field boundaries, state transitions such as 0 → 1 → 2 → 1 → 0 on the badge, and targeted end-to-end purchases. The smoke subset checks four critical entry points. The regression suite also covers sorting, navigation and monetary calculations.

## Architecture

- **JUnit 5 and Maven** handle lifecycle, parameterized cases, tag filtering and Surefire XML.
- **Selenium WebDriver 4 and Selenium Manager** run Chrome and Firefox with a fresh browser session for every invocation. Driver binaries are provisioned as needed.
- **Page Objects** own locators, explicit waits and navigation. Tests own assertions and compare observed UI values, including exact `BigDecimal` prices.
- **Allure Report and SLF4J with Logback** record scenario metadata, steps, browser details and failure evidence. Screenshots and URLs are captured while the failed session is still available.
- **Git and GitHub Actions** support review and a two-browser CI matrix.

```text
.
├── .github/workflows/tests.yml
├── docs/
│   ├── requirements.md
│   ├── test-plan.md
│   ├── test-cases.md
│   ├── coverage-matrix.md
│   ├── bug-report-template.md
│   └── ai-workflow.md
├── src/test/
│   ├── java/com/hannakrykunova/
│   │   ├── base/        BaseTest, DriverFactory
│   │   ├── pages/       BasePage and six application Page Objects
│   │   ├── tests/       LoginTest, InventoryTest, CartTest, CheckoutTest
│   │   ├── utils/       Configuration, waits, screenshots and test data
│   │   └── extensions/ TestFailureExtension
│   └── resources/      App settings, JUnit, Allure and Logback
├── .gitignore
├── AGENTS.md
├── README.md
└── pom.xml
```

## Set up locally

1. Clone the repository or open your existing checkout, then work from the directory containing `pom.xml`.
2. Install JDK 21, Maven 3.9 or newer, and Chrome or Firefox. Make sure `mvn -v` reports Java 21.
3. Allow access to SauceDemo, Maven Central or an equivalent Maven mirror, and browser vendor download hosts for Selenium Manager. Use a mirror that resolves the versions pinned in `pom.xml`.
4. Run `mvn clean test-compile`, then run the smoke command below. The framework uses the public demo login accounts and synthetic checkout data.

In IntelliJ IDEA, open the root folder or `pom.xml` as a Maven project. Set **Project SDK** to JDK 21 and use JDK 21 under **Build Tools → Maven → Runner**. Reload the Maven project after editing the POM. Use a Maven run configuration for suite commands or run an individual JUnit test from the gutter. For direct IDE runs, keep the working directory at the project root so evidence is written under its `target/`.

## Run the tests

```bash
# All tests, headed Chrome by default
mvn clean test

# Select the browser
mvn clean test -Dbrowser=chrome
mvn clean test -Dbrowser=firefox

# Run without a desktop window
mvn clean test -Dheadless=true
mvn clean test -Dbrowser=firefox -Dheadless=true

# Select suites and a single test class
mvn clean test -Dgroups=smoke
mvn clean test -Dgroups=regression
mvn clean test -Dgroups=negative
mvn clean test -Dgroups=e2e
mvn clean test -Dtest=LoginTest

# Combine browser, mode and suite
mvn clean test -Dbrowser=firefox -Dheadless=true -Dgroups=regression
```

Maven system properties override [configuration defaults](src/test/resources/config.properties).

| Property | Default | Meaning |
| --- | --- | --- |
| `baseUrl` | `https://www.saucedemo.com/` | Application root |
| `browser` | `chrome` | `chrome` or `firefox` |
| `headless` | `false` | Run with no visible window when `true` |
| `explicitWait` | `10` | UI wait in seconds |
| `pageLoadTimeout` | `40` | Page-load timeout in seconds |
| `windowWidth` | `1440` | Requested window width in pixels |
| `windowHeight` | `1000` | Requested window height in pixels |

Tests run sequentially by default. Enable two JUnit workers with `-Djunit.jupiter.execution.parallel.enabled=true` when appropriate for the target environment.

## View reports

```bash
mvn allure:report
mvn allure:serve
```

Run either command after a test run, including one with failures. The first generates `target/site/allure-maven-plugin/index.html`. The second builds a temporary report and serves it locally. The Maven plugin provisions its pinned Allure distribution on first use. Surefire XML is in `target/surefire-reports/`, raw Allure results are in `target/allure-results/`, and failure PNGs are in `target/screenshots/` when capture succeeds. Archive useful evidence before the next `mvn clean`.

## Continuous integration

[The workflow](.github/workflows/tests.yml) runs headlessly on pushes to `main`, pull requests and manual dispatch. GitHub-hosted Ubuntu runners supply Chrome and Firefox. Each matrix job sets up Java 21, caches Maven dependencies and uploads its Surefire XML, Allure results and report, and available failure screenshots for 14 days. Both jobs can finish independently. Failed tests fail their job and the artifact steps still run.

## Test documentation

- [Requirements and acceptance criteria](docs/requirements.md)
- [Test plan, risk assessment and exit criteria](docs/test-plan.md)
- [Test cases and expected results](docs/test-cases.md)
- [Requirements traceability matrix](docs/coverage-matrix.md)
- [Bug report template](docs/bug-report-template.md)
- [AI-assisted development and owner review workflow](docs/ai-workflow.md)
- [Persistent agent instructions](AGENTS.md)

## Known limitations and future improvements

The public deployment can change independently of this repository. The suite uses the static desktop catalogue and its current six products, UI copy and sample checkout tax. SauceDemo allows empty-cart users to open checkout. The test records that behavior and stops before placing an empty order. The scoped checkout is simulated and the CI matrix is desktop Chrome and Firefox.

Future work could add targeted coverage for the dynamic catalogue and PDF order export, plus responsive and accessibility checks after their requirements are defined.

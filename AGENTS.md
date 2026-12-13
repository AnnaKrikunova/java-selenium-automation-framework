# Agent instructions

## Project purpose

This repository is Hanna Krykunova's Java QA automation portfolio for the public SauceDemo storefront. Its purpose is to demonstrate maintainable black-box automation, practical test design and traceable evidence. Read the [requirements](docs/requirements.md), [test plan](docs/test-plan.md) and [traceability matrix](docs/coverage-matrix.md) before changing coverage.

## Stack and architecture

- Keep the root Maven project and Java 21 target. Use Selenium WebDriver 4 with Selenium Manager, JUnit Jupiter 5, Allure, SLF4J and Logback. Keep dependency and plugin versions explicit. The GitHub Actions matrix targets Chrome and Firefox.
- Place test code under `src/test/java/com/hannakrykunova`. Match lowercase package declarations to the `base`, `pages`, `tests`, `utils` and `extensions` directories. Use PascalCase class names and descriptive camelCase methods. Place configuration in `src/test/resources`.
- Keep setup and teardown in `BaseTest` and browser construction in `DriverFactory`. Keep UI details in Page Objects, business checks in tests, data and focused support in `utils`, and failure interception in `TestFailureExtension`.
- Reuse existing Page Objects and navigation methods. Return the destination page when a user action navigates. Expose observed data through small typed values such as `BasePage.Item`. Document new persistent abstractions and keep application-specific assertions in the test classes.

## WebDriver, locators and synchronization

- Create a fresh browser session for every invocation, including parameter sets. Use JUnit per-method instances and instance-scoped state. Keep the suite safe to run concurrently with separate sessions and unique artifact paths.
- Configure browser, headless mode, timeouts, base URL and window dimensions through `ConfigReader`. Accept Maven system-property overrides. Call `quit()` during teardown and after partial initialization when a session exists.
- Inspect the live application before choosing locators and exact expected results. Prefer stable `data-test` hooks, verified IDs and selectors scoped to the component. Avoid absolute XPath and selectors based on visual position. Treat the public upstream source as supporting evidence and confirm deployed behavior independently.
- Use explicit waits for visibility, clickability and navigation. Keep implicit waits at zero and avoid fixed sleeps. Wait for an observable UI condition. Preserve test assertions that detect the behavior under test.
- For asynchronously loaded product images, wait for the load to finish before checking visibility and natural dimensions. An existing image element alone does not establish that its asset has decoded.

## Test design and naming

- Give each case a stable ID using `AUTH`, `INV`, `CART` or `CHECKOUT` plus a three-digit number. Start each JUnit display name or parameterized invocation name with that ID so the failure files and Allure labels stay traceable. Name Java test methods for the expected behavior.
- Use positive and negative cases, meaningful boundaries, equivalence partitions, state transitions and targeted end-to-end journeys. Prioritize high-risk outcomes. Parameterize shared flows and error partitions when the inputs and expected outcomes supply distinct coverage.
- Tag every case `regression`. Apply `smoke`, `negative` and `e2e` to appropriate subsets. Preserve independent Maven group selection.
- Assert actual UI state, text, navigation and values with messages that identify the failure. Assert visible product order for sorting and use `BigDecimal` with explicit scale and rounding for money. Avoid vacuous collection checks, hard-coded order assumptions where ties are legitimate and duplicate coverage.
- Create data within each test and avoid order dependencies, shared browser state and retries. Browser errors and assertion failures should remain visible to Maven and CI.

## Data, privacy and evidence

- Use the public demo personas and synthetic checkout data. Keep common inputs in `TestData` and scenario-specific partitions near the tests that exercise them. Avoid private credentials, tokens, personal test data and proprietary assets.
- Keep passwords out of log messages, Allure parameters and browser diagnostics emitted by this framework. For evidence collection, preserve the original failure and attach screenshots, URL, browser metadata and relevant errors when available. Capture test and setup failures before teardown.
- Write Surefire XML, Allure results and screenshots under `target/`. Keep generated artifacts and local configuration out of Git. Review screenshots and logs before externally sharing them.
- Use a real execution result to report passed, failed and skipped cases. Distinguish verified behavior from assumptions and mention specific unverified paths if the public site or a browser is unavailable.

## Execution and CI

```bash
mvn clean test-compile
mvn clean test -Dbrowser=chrome -Dheadless=true -Dgroups=smoke
mvn clean test -Dbrowser=chrome -Dheadless=true -Dgroups=regression
mvn clean test -Dbrowser=firefox -Dheadless=true -Dgroups=regression
mvn clean test -Dgroups=negative
mvn clean test -Dgroups=e2e
mvn clean test -Dtest=LoginTest
mvn allure:report
mvn allure:serve
```

Keep `.github/workflows/tests.yml` compatible with GitHub-hosted Ubuntu runners and maintained actions. Test both browsers headlessly, preserve failed-test evidence, and keep test failures visible in job status. Check workflow syntax locally where possible and reserve claims about GitHub runs for results observed there.

## Requirement changes

1. Read the latest requirements document.
2. Compare it with the previous version using Git history. Record when there is no prior revision.
3. Identify changed requirements and affected business flows.
4. Analyse existing automated test coverage.
5. Identify missing, outdated or duplicated tests.
6. Update the coverage matrix to show changed and affected coverage.
7. Propose relevant test changes and explain any change in existing behavior.
8. Implement approved changes using existing framework components.
9. Execute affected tests and regression tests.
10. Report results, failures, limitations and remaining risks.

Verify actual application behavior before generating tests. If a live check is unavailable, record which expected results and locators remain assumptions and report the verification needed. Explain substantial changes to existing tests and obtain the repository owner's approval before changing their behavior.

Update requirements, cases, traceability and run documentation together. Recalculate coverage for the documented requirement set and keep coverage separate from pass rate. Follow the [AI workflow](docs/ai-workflow.md) and record real mistakes and corrections when verified. Obtain explicit authorization before pushing, publishing or creating a remote repository.

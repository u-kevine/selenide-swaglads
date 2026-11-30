# Swag Labs UI Test Automation with Selenide

Automated UI tests for [Swag Labs](https://www.saucedemo.com/) built with **Selenide 7 + TestNG + Allure**,
structured with the Page Object Model, runnable headless on Chrome/Firefox/Edge, in Docker, and on every commit via GitHub Actions (or Jenkins).

## Tech stack

| Concern | Tool |
|---|---|
| Browser automation, waits, assertions | Selenide 7.5 (on Selenium 4) |
| Test runner, groups, data providers, soft asserts | TestNG 7.10 |
| Reporting | Allure 2 (+ Selenide step logging), Surefire/TestNG XML |
| Test data | JSON files (Jackson) + Datafaker for random customers |
| Containers | Docker, Docker Compose, Selenium standalone images |
| CI | GitHub Actions (primary), Jenkinsfile (alternative) |

## Project structure

```
selenide-swaglabs/
├── pom.xml
├── Dockerfile / docker-compose.yml
├── Jenkinsfile
├── .github/workflows/ui-tests.yml
└── src/test
    ├── java/com/swaglabs
    │   ├── config/        TestConfig (settings resolution), DriverConfig (Selenide setup, browser options)
    │   ├── data/          records + TestData loader (users, products, checkout data), SortOption
    │   ├── components/    HeaderComponent (cart badge, burger menu)
    │   ├── pages/         LoginPage, InventoryPage, ProductDetailsPage, CartPage,
    │   │                  CheckoutInfoPage, CheckoutOverviewPage, CheckoutCompletePage, BasePage
    │   ├── utils/         PriceUtils, FailureArtifacts (screenshots), AllureEnvironment
    │   └── tests/
    │       ├── BaseTest
    │       ├── smoke/       LoginTest, ProductTest
    │       └── regression/  CartTest, CheckoutTest
    └── resources
        ├── config.properties, allure.properties, simplelogger.properties
        ├── suites/        smoke.xml, regression.xml, all.xml
        └── testdata/      users.json, products.json, checkout.json
```

## Prerequisites

Java 17+, Maven 3.9+, and Chrome and/or Firefox installed locally. Drivers are resolved automatically by Selenium Manager. For containers you only need Docker.

## Running the tests

```bash
mvn test                                   # full suite, headless Chrome
mvn test -Dsuite=smoke                     # smoke suite only
mvn test -Dsuite=regression -Dbrowser=firefox
mvn test -Dheadless=false                  # watch the browser
mvn test -Dremote=http://localhost:4444/wd/hub   # against a Selenium Grid
```

| Property | Env variable | Default | Meaning |
|---|---|---|---|
| `suite` | – | `all` | `smoke`, `regression` or `all` (file in `src/test/resources/suites`) |
| `browser` | `BROWSER` | `chrome` | `chrome`, `firefox`, `edge` |
| `headless` | `HEADLESS` | `true` | headless mode |
| `baseUrl` | `BASE_URL` | `https://www.saucedemo.com` | application under test |
| `timeout` | `TIMEOUT` | `8000` | Selenide automatic wait (ms) |
| `browserSize` | `BROWSER_SIZE` | `1920x1080` | window size |
| `remote` | `REMOTE` | empty | Selenium Grid URL |

Classes run in parallel (3 threads); each test gets its own fresh browser, so tests are independent.

## Test coverage

**Smoke suite** (`-Dsuite=smoke`, 20 test executions)

| Class | Scenarios |
|---|---|
| LoginTest | valid login, locked-out user, 4 data-driven invalid credential cases, dismiss error, logout, direct URL access blocked without login, performance-glitch user |
| ProductTest | full catalog with prices (soft asserts), sort Z→A, price low→high, price high→low, keyword product search (4 data-driven keywords), details page matches card (soft asserts), add to cart from details page |

**Regression suite** (`-Dsuite=regression`, 16 test executions)

| Class | Scenarios |
|---|---|
| CartTest | badge counting, cart contents with price/quantity, remove from cart page, remove from inventory, cart persists while shopping, empty cart, reset app state |
| CheckoutTest | end-to-end checkout for 3 order combinations with item total / 8% tax / total verification (soft asserts), 4 data-driven form validation cases, cancel on information step, cancel on overview step |


## Assertions and waits

Hard assertions use Selenide conditions (`shouldHave(exactTexts(...))`, `shouldBe(visible)`), which wait automatically up to `timeout` before failing, so there are no `Thread.sleep` calls anywhere. Soft assertions use TestNG `SoftAssert` where several independent values should all be reported in one run (catalog prices, product details, checkout totals).

## Screenshots on failure

Failures are captured in two complementary ways. Selenide (`Configuration.screenshots = true`) plus the `AllureSelenide` listener screenshot every failed Selenide assertion. `BaseTest.tearDown` calls `FailureArtifacts.capture` for any failed test, including TestNG and soft assertion failures, saving PNG and HTML to `target/selenide-reports` and attaching screenshot, URL and page source to Allure.

## Reports

```bash
mvn allure:serve        # build and open the report in a browser
mvn allure:report       # static report in target/allure-report
```

The Allure report shows Epic/Feature/Story grouping, severity, every Selenide action as a step, failure screenshots, environment info (browser, headless, URL) and, on CI, history trends. Surefire XML reports are in `target/surefire-reports`.

## Docker

```bash
docker compose up --build --exit-code-from tests-chrome tests-chrome
SUITE=smoke docker compose up --build --exit-code-from tests-chrome tests-chrome
docker compose --profile firefox up --build --exit-code-from tests-firefox tests-firefox
docker compose --profile report up allure          # Allure UI on http://localhost:5050
docker compose down -v
```

The runner image holds only JDK and Maven with dependencies pre-cached; browsers run in official Selenium containers with health checks. Results are written to `./target` on the host. While tests run you can watch the browser at http://localhost:7900 (password `secret`). On Apple Silicon, use `selenium/standalone-chromium` instead of `standalone-chrome`.

## CI: GitHub Actions

`.github/workflows/ui-tests.yml` runs on every push and pull request, nightly on weekdays and on demand:

1. **test** runs a matrix of smoke on Chrome, plus regression on Chrome and Firefox, in parallel
2. **docker** runs the smoke suite through Docker Compose and Selenium Grid
3. **report** merges all results, keeps history from `gh-pages`, builds Allure and publishes it to GitHub Pages (pushes to main only; on other runs it's a downloadable artifact), then writes a job summary and posts the result of every run (passed, failed or cancelled) to Slack with links to the run and the report

Test results also appear as GitHub checks, and screenshots are uploaded as artifacts on failure.

Setup steps:

1. Enable GitHub Pages from the `gh-pages` branch (created on the first run on main).
2. Create a Slack incoming webhook (api.slack.com/apps → Create New App → Incoming Webhooks → Add New Webhook to Workspace) and pick the channel for alerts.
3. Add it as the repository secret `SLACK_WEBHOOK_URL` (Settings → Secrets and variables → Actions).

Without the secret the Slack step is skipped. GitHub also e-mails the commit author about failed runs by default.

### Notifications

Every run posts a message to Slack: green for passed, red for failed, yellow for cancelled. Each message shows the smoke, regression and Docker results, the branch, who triggered the run, and links to the run and the Allure report.

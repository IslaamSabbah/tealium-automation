# Tealium Ecommerce – Web Automation Framework

A production-grade Selenium + TestNG automation suite for the
[Tealium Ecommerce Demo](https://ecommerce.tealiumdemo.com) site,
built as part of the Axis Technical Assessment (V2).

---

## Table of Contents

1. [Framework Overview](#framework-overview)
2. [Tech Stack & Justification (ROI)](#tech-stack--justification-roi)
3. [Project Structure](#project-structure)
4. [Prerequisites](#prerequisites)
5. [Setup & Run](#setup--run)
6. [Viewing the Allure Report](#viewing-the-allure-report)
7. [Test Cases Coverage](#test-cases-coverage)
8. [Configuration](#configuration)
9. [Adding New Tests](#adding-new-tests)

---

## Framework Overview

The framework covers three features as specified:

| Feature | Tests |
|---------|-------|
| **F1 – User Registration** | TC_REG_001 · TC_REG_002 · TC_REG_003 · TC_REG_004 |
| **F2 – User Login** | TC_LOG_001 · TC_LOG_002 · TC_LOG_003 |
| **F3 – Add Product to Cart** | TC_CART_001 (full end-to-end flow) |

---

## Tech Stack & Justification (ROI)

### Selenium WebDriver 4
- **Why**: The most widely adopted open-source browser automation library.
  Zero licensing cost; huge community; works with every major browser.
- **ROI**: Any engineer joining the team already knows it, reducing ramp-up time.

### TestNG
- **Why over JUnit**: Built-in data providers (`@DataProvider`), soft assertions,
  group-based execution, and richer lifecycle annotations (`@BeforeSuite`, etc.).
- **ROI**: Allows running only the smoke group in CI and the full suite nightly,
  saving pipeline time.

### WebDriverManager
- **Why**: Automatically downloads the correct browser driver binary at runtime.
  No more "chromedriver version mismatch" failures across team machines.
- **ROI**: Eliminates a common source of local setup failures; zero manual
  driver management.

### Allure Reports
- **Why**: Generates rich, interactive HTML reports with step-by-step traces,
  screenshots on failure, and severity classifications.
- **ROI**: Stakeholders and managers can understand test results without reading
  code. Failure evidence (screenshot + step log) is attached automatically.

### Apache POI (Excel data)
- **Why**: Reads `.xlsx` test data files directly in Java without external services.
- **ROI**: QA analysts and product owners can maintain test data in a familiar
  spreadsheet — no code changes required for data updates.

### Page Object Model (POM)
- **Why**: Each page's locators and actions live in one class. When a locator
  changes, only one file needs updating regardless of how many tests use it.
- **ROI**: Drastically reduces maintenance cost as the UI evolves.

### SLF4J + Logback
- **Why**: Structured, levelled logging with a single log file per run.
- **ROI**: Faster debugging; CI pipelines can grep for `ERROR` or `WARN` lines.

---

## Project Structure

```
tealium-automation/
├── src/
│   ├── main/java/com/axis/tealium/
│   │   ├── config/
│   │   │   └── ConfigReader.java          # Reads config.properties (singleton)
│   │   ├── pages/
│   │   │   ├── BasePage.java              # Shared WebDriver helpers (DRY base)
│   │   │   ├── RegistrationPage.java      # F1 page object
│   │   │   ├── LoginPage.java             # F2 page object
│   │   │   ├── AccountDashboardPage.java  # Post-login dashboard
│   │   │   ├── NavigationBar.java         # Hover mega-menu
│   │   │   ├── ShoesPage.java             # Category listing + sort
│   │   │   └── ProductDetailPage.java     # PDP – colour, size, add to cart
│   │   └── utils/
│   │       ├── DriverFactory.java         # ThreadLocal WebDriver management
│   │       ├── WaitUtils.java             # Explicit wait helpers
│   │       ├── ScreenshotUtils.java       # Allure screenshot attachment
│   │       └── ExcelReader.java           # Apache POI Excel data reader
│   └── test/
│       ├── java/com/axis/tealium/tests/
│       │   ├── BaseTest.java              # @BeforeMethod / @AfterMethod setup
│       │   ├── RegistrationTest.java      # F1 test class
│       │   ├── LoginTest.java             # F2 test class
│       │   └── AddToCartTest.java         # F3 end-to-end test class
│       └── resources/
│           ├── config.properties          # Browser, URL, timeouts
│           ├── testng.xml                 # Suite definition
│           ├── allure.properties          # Allure results directory
│           ├── logback.xml                # Logging config
│           └── testdata/
│               └── TestData.xlsx          # All test data (no hard-coded data in code)
└── pom.xml
```

---

## Prerequisites

| Requirement | Version |
|-------------|---------|
| Java JDK    | 11 or higher |
| Maven       | 3.8+ |
| Chrome      | Latest stable (WebDriverManager handles the driver) |
| Git         | Any recent version |

Verify your setup:
```bash
java -version
mvn -version
```

---

## Setup & Run

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/tealium-automation.git
cd tealium-automation
```

### 2. Configure

Open `src/test/resources/config.properties` and adjust if needed:

```properties
base.url=https://ecommerce.tealiumdemo.com
browser=chrome          # chrome | firefox | edge
headless=false          # set true for CI
```

> **Important**: Before running F3 (AddToCartTest), ensure the test account
> `johndoe_test@mailtest.com` exists on the site, or update `TestData.xlsx`
> (sheet: `Login` and `AddToCart`) with a valid registered email/password.

### 3. Run all tests

```bash
mvn clean test
```

### 4. Run a specific test class

```bash
mvn clean test -Dtest=LoginTest
mvn clean test -Dtest=RegistrationTest
mvn clean test -Dtest=AddToCartTest
```

### 5. Run headless (for CI)

```bash
mvn clean test -Dheadless=true
```

---

## Viewing the Allure Report

After the test run:

```bash
# Option A – serve the report locally (opens browser automatically)
mvn allure:serve

# Option B – generate the static HTML report in target/site/allure-maven-plugin/
mvn allure:report
```

The report shows:
- Per-test step breakdown with Allure `@Step` annotations
- Screenshots automatically attached on failure
- Severity, epic, and feature labels for easy filtering

---

## Test Cases Coverage

### F1 – User Registration

| TC ID | Description | Expected |
|-------|-------------|----------|
| TC_REG_001 | Valid registration | Redirect to dashboard + success message |
| TC_REG_002 | Empty form submission | Required-field errors shown |
| TC_REG_003 | Invalid email format | Email format error shown |
| TC_REG_004 | Passwords do not match | Mismatch error shown |

### F2 – User Login

| TC ID | Description | Expected |
|-------|-------------|----------|
| TC_LOG_001 | Valid credentials | Redirect to account dashboard |
| TC_LOG_002 | Wrong password | Error: invalid credentials |
| TC_LOG_003 | Unregistered email | Error message shown |

### F3 – Add Product from Accessories to Cart

| TC ID | Description | Assertions |
|-------|-------------|------------|
| TC_CART_001 | Full E2E: login → accessories hover → shoes page → sort by price → select Dorian Shoes → choose colour & size → add to cart | 7 individual assertions (one per step) |

---

## Configuration

All configurable values live in `src/test/resources/config.properties`:

| Key | Default | Description |
|-----|---------|-------------|
| `base.url` | `https://ecommerce.tealiumdemo.com` | Application under test |
| `browser` | `chrome` | Browser: chrome, firefox, edge |
| `headless` | `false` | Headless mode for CI |
| `implicit.wait` | `10` | Implicit wait in seconds |
| `explicit.wait` | `15` | Explicit wait timeout |
| `page.load.timeout` | `30` | Page load timeout |
| `screenshot.on.failure` | `true` | Auto-capture on failure |
| `test.data.file` | `src/test/resources/testdata/TestData.xlsx` | Excel data path |

---

## Adding New Tests

1. Create a new Page Object in `src/main/java/com/axis/tealium/pages/` extending `BasePage`.
2. Add test data rows to `TestData.xlsx` in the appropriate sheet.
3. Create a test class in `src/test/java/com/axis/tealium/tests/` extending `BaseTest`.
4. Add the class to `testng.xml` under the appropriate `<test>` block.

No need to change driver or configuration code — everything is wired through `BaseTest`.

---

*Framework by Islam Sabbah — Axis Technical Assessment V2*

# Java Selenium Grid Framework

Test automation framework for a web shop (UI) and a booking service (API), with a quality gate in CI.

[![Tests](https://github.com/hetal306/java-selenium-grid-framework/actions/workflows/tests.yml/badge.svg)](https://github.com/hetal306/java-selenium-grid-framework/actions/workflows/tests.yml)
![Java 21](https://img.shields.io/badge/Java-21-437291)
[![License](https://img.shields.io/github/license/hetal306/java-selenium-grid-framework)](LICENSE)
![Last commit](https://img.shields.io/github/last-commit/hetal306/java-selenium-grid-framework)

![Allure report of the regression suite: 27 of 27 tests passed](assets/cover.png)

## Problem

UI tests are slow when they run one after another, and parallel runs often turn flaky. A red or green build also
says little about how many tests passed. This framework runs the same tests locally, on a Selenium Grid and in CI,
and stores every result so that a build can be judged by its pass rate.

## Key features

- **One suite, three places to run it:** local browser, Selenium Grid in Docker, or GitHub Actions, chosen with a
  system property.
- **Parallel and cross-browser:** one browser per thread, on Chrome/Chromium and Firefox.
- **UI and API tests:** page objects for the shop; a REST Assured client with typed request and response models for
  the booking service.
- **SQL quality gate:** results go into an H2 database, and the build fails below a 90% pass rate.
- **Failure evidence:** the Allure report contains a screenshot of each failed UI test and every API request.
- **Smoke and regression suites,** with data providers for invalid logins, orders and incomplete checkouts.

## Architecture

```mermaid
flowchart LR
    subgraph tests [Tests]
        UI[LoginTest<br/>PurchaseFlowTest]
        API[BookingTest]
    end

    UI --> Pages[Page objects<br/>BasePage holds all waiting]
    UI --> Driver[DriverFactory<br/>one browser per thread]
    Driver -->|execution=local| Local[Chrome / Firefox]
    Driver -->|execution=grid| Grid[Selenium Grid<br/>Docker Compose]
    Local --> Shop[(Sauce Demo)]
    Grid --> Shop

    API --> Client[BookingClient<br/>REST Assured]
    Client --> Booker[(Restful Booker)]

    tests --> Listener[TestListener]
    Listener --> DB[(H2 results database)]
    DB --> Gate{QualityGate<br/>pass rate at least 90%}
    tests --> Allure[Allure report]
```

`ConfigReader` supplies every setting: system property first, then environment variable, then `config.properties`.

Systems under test: [Sauce Demo](https://www.saucedemo.com) and
[Restful Booker](https://restful-booker.herokuapp.com). Both are public practice sites, and the credentials in
`config.properties` are the ones they publish.

## Tech stack

| Area | Tools |
| --- | --- |
| Language, build | Java 21, Gradle |
| UI tests | Selenium 4, Page Object Model |
| API tests | REST Assured, Jackson records |
| Test runner | TestNG |
| Parallel browsers | Selenium Grid in Docker (Chromium, Firefox) |
| Results | H2 database, SQL quality gate, Allure report |
| CI | GitHub Actions |

## Getting started

You need Java 21 and Chrome or Firefox. Docker is needed only for the Grid.

```bash
git clone https://github.com/hetal306/java-selenium-grid-framework.git
cd java-selenium-grid-framework
./gradlew test                                      # regression suite, visible Chrome
./gradlew test -Psuite=smoke -Dheadless=true        # smoke suite, no browser window
./gradlew test -Dbrowser=firefox -Dheadless=true    # Firefox
```

### On the Selenium Grid

```bash
docker compose up -d --wait
./gradlew test -Dexecution=grid -Dbrowser=firefox
docker compose down
```

Grid console: http://localhost:4444. Watch the browsers live on http://localhost:7900 (Chromium) and
http://localhost:7901 (Firefox), password `secret`.

### Reports and quality gate

```bash
./gradlew clean test qualityGate --continue
./gradlew allureServe         # builds the Allure report and opens it; Ctrl+C to stop
```

`--continue` lets the quality gate run even when a test has failed; a failed test still makes the build red.

## Results

- **Flaky tests fixed:** repeating the affected test 120 times with 4 parallel browsers gave 15 failures before the
  fix and none after it. The shop re-renders after a click, so a button could go stale between being found and being
  clicked. `BasePage` now finds and uses an element in one wait.
- **27 regression tests** run on Chrome and Firefox on every push, and the smoke suite runs on the Grid.

## Design notes

- **Config tests run alone.** They change system properties that the parallel tests also read.
- **API tests create and delete their own bookings,** because Restful Booker is shared by everyone who uses it.

## Project structure

```
src/main/java/com/portfolio/
  config/   ConfigReader
  driver/   DriverFactory: one browser per thread, local or on the Grid
  pages/    page objects; BasePage holds all waiting
  api/      BookingClient, request and response models, test data factory
  db/       ResultsRepository (stores results), QualityGate (checks the pass rate)
src/test/java/com/portfolio/
  ui/ api/ config/ driver/   tests
  listeners/                 TestListener: screenshot on failure, saves each result
src/test/resources/suites/   smoke.xml, regression.xml
docker-compose.yml           Selenium Grid: hub, Chromium and Firefox nodes
.github/workflows/tests.yml  regression on Chrome and Firefox, smoke on the Grid
```

## License

[MIT](LICENSE)

## Contact

Hetal Thakkar · [LinkedIn](https://linkedin.com/in/hetal-thakkar3006) · [GitHub](https://github.com/hetal306)

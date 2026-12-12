# Java Selenium Grid Framework

Test automation framework for a web shop (UI) and a booking service (API). It runs locally, on a Selenium Grid
in Docker, and on GitHub Actions, and stores every result in a database that a quality gate reads.

## Tech stack

| Area | Tools |
| --- | --- |
| Language, build | Java 21, Gradle |
| UI tests | Selenium 4, Page Object Model |
| API tests | REST Assured, Jackson records |
| Test runner | TestNG (data providers, parallel runs, smoke and regression suites) |
| Parallel browsers | Selenium Grid in Docker (Chromium, Firefox) |
| Results | H2 database + SQL quality gate, Allure report |
| CI | GitHub Actions |

Systems under test: [Sauce Demo](https://www.saucedemo.com) and
[Restful Booker](https://restful-booker.herokuapp.com). Both are public practice sites, and the credentials in
`config.properties` are the ones they publish.

## Project layout

```
src/main/java/com/portfolio/
  config/   ConfigReader: system property, then environment variable, then config.properties
  driver/   DriverFactory: one browser per thread, local or on the Grid
  pages/    page objects; BasePage holds all waiting
  api/      BookingClient, request and response models, test data factory
  db/       ResultsRepository (stores results), QualityGate (checks the pass rate)
src/test/java/com/portfolio/
  ui/ api/ config/ driver/   tests
  listeners/                 TestListener: screenshot on failure, saves each result
src/test/resources/suites/   smoke.xml, regression.xml
```

## Run the tests

You need Java 21 and Chrome or Firefox. Docker is needed only for the Grid.

```bash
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

The quality gate fails below a 90% pass rate. `--continue` lets it run even when a test has failed; a failed
test still makes the build red.

## Design notes

- **Finding and using an element happen in one wait.** The shop re-renders after a click, so a button could go
  stale between being found and being clicked. Repeating the affected test 120 times with 4 parallel browsers
  gave 15 failures before this change and none after it.
- **Config tests run alone.** They change system properties that the parallel tests also read.
- **API tests create and delete their own bookings,** because Restful Booker is shared by everyone who uses it.

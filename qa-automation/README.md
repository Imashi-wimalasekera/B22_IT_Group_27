# QA Training App - Test Automation (Group 27)

Automated API and UI tests for the QA Training App (SRS v2.2) using
**Java 21, Maven, Cucumber, Playwright (UI), RestAssured (API) and Jenkins**.

## 1. What is automated

| Member | Module | API features | UI features |
|---|---|---|---|
| 1 | Login, access control | `api/m1_auth.feature` | `ui/m1_login.feature` |
| 2 | Dashboard, Categories | `api/m2_categories.feature` | `ui/m2_categories.feature` |
| 3 | Plants | `api/m3_plants.feature` | `ui/m3_plants.feature` |
| 4 | Sales, Buy Plant | `api/m4_sales.feature` | (add) |
| 5 | Users, Registration (30 spreadsheet cases, plus 2 supplemental API regressions) | `api/m5_registration.feature` | `ui/m5_users.feature` |
| 6 | Catalog, Details, My Purchases | `api/m6_catalog.feature` | `ui/m6_catalog.feature` |

Scenarios that fail because of a reported bug carry the tags `@known @BUG-xxx`.

## 2. Prerequisites

* JDK 21, Maven 3.9+, Git
* MySQL and the QA Training App running on `http://localhost:8080`
  (`curl http://localhost:8080/api/health` must show `UP`)
* Playwright Chromium browser, once per computer:

```
mvn test-compile
mvn exec:java -e "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.classpathScope=test" "-Dexec.args=install chromium"
```

The `chromium` argument is intentional; omitting it asks Playwright to install all supported browsers.

## 3. Run

```
mvn test                                          # everything
mvn test '-Dcucumber.filter.tags=@smoke'          # smoke set
mvn test '-Dcucumber.filter.tags=@m3'             # Member 3 API and UI tests
mvn test '-Dcucumber.filter.tags=@m5'             # one member's module
mvn test '-Dcucumber.filter.tags=not @known'      # the "gate": all except known bugs
mvn test '-Dcucumber.filter.tags=@known'          # only the known-bug scenarios
mvn test '-Dheadless=false'                       # watch the browser
mvn test '-DbaseUrl=http://other-host:8080'       # another server
mvn test '-Dcucumber.filter.tags=@BUG-001'        # to run a specific bug
mvn test '-Dcucumber.filter.name=.*M5-API-002.*'  # run a specific test case
```

In PowerShell, quote the entire `-Dproperty=value` argument as shown above, not only the value.

Reports are written under `qa-automation/target/` when Maven is run from the repository root:
`cucumber-report.html`, `surefire-reports/`, and `screenshots/`. A screenshot is saved for every
UI scenario; failed UI scenarios are also attached to the Cucumber report. API-only scenarios do
not produce screenshots.

## 4. Folder structure

```
pom.xml, Jenkinsfile, scripts/check-health.ps1
src/test/java/com/group/
  RunCucumberTest.java        runner (tags, report plugins)
  config/Config.java          base URL and default accounts
  support/TestContext.java    data shared inside one scenario
  support/Data.java           unique names
  api/ApiClient.java          RestAssured helper and test data builders
  hooks/Hooks.java            starts/stops Playwright for @ui scenarios, screenshot on failure
  pages/                      page objects (locators of one page each)
  steps/CommonSteps.java      shared steps (define a sentence only once!)
  steps/M1..M6*Steps.java     one step class per member
src/test/resources/features/
  api/*.feature, ui/*.feature
```

## 5. How to add your scenarios (team members)

1. `git checkout -b feature/m<N>-<module>`
2. Add scenarios to your own `.feature` files (keep the tags `@api` or `@ui`, and `@m<N>`).
3. Add Java steps to your own `M<N>...Steps.java`. Reuse sentences from `CommonSteps`.
4. Every scenario creates its own data (`Data.unique(...)`, `ApiClient` builders). No `Thread.sleep`.
5. Scenario fails because of a bug we reported? Add `@known @BUG-xxx`. Never use `@Disabled`.
6. `mvn test`, commit, push, open a pull request.

## 6. CI/CD (Jenkins)

`Jenkinsfile` stages: Checkout -> Check application -> Gate tests (`not @known`) ->
Known-bug tests (`@known`, may be yellow) -> reports and screenshots archived.
Start Jenkins on port 8081 (`java -jar jenkins.war --httpPort=8081`) because the app uses 8080.

## 7. Team

| Member | Index no. | Module |
|---|---|---|
| 1 | 225114N | Login, access control |
| 2 | 224202B | Dashboard, Categories |
| 3 | 224009N | Plants |
| 4 | 225106R | Sales, Buy Plant |
| 5 | 224219H | Users, Registration |
| 6 | 224085P | Catalog, Details, My Purchases |

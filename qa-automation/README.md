# QA Training App - Test Automation (Group 27)

Automated API and UI tests for the QA Training App (SRS v2.2) using
**Java 21, Maven, Cucumber, Playwright (UI), RestAssured (API) and Jenkins**.

## 1. What is automated

| Member | Module | API features | UI features |
|---|---|---|---|
| 1 | Login, access control, plant catalog | `api/m1_auth.feature`, `api/catalog_225114N.feature` | `ui/m1_login.feature`, `ui/catalog_225114N.feature` |
| 2 | Dashboard, Categories | `api/m2_categories.feature` | `ui/m2_categories.feature` |
| 3 | Plants | `api/m3_plants.feature` | `ui/m3_plants.feature` |
| 4 | Sales, Buy Plant | `api/m4_sales.feature` | Not covered (no UI feature file) |
| 5 | Users, Registration (30 spreadsheet cases, plus 2 supplemental API regressions) | `api/m5_registration.feature` | `ui/m5_users.feature` |
| 6 | Catalog, Details, My Purchases | `api/m6_catalog.feature` | `ui/m6_catalog.feature` |

Scenarios that fail because of a reported bug carry the tags `@known @BUG-xxx`.
The Member 1 catalog suite retains its own `@catalog225114N` selector and is run separately
from `@m1`. Bug IDs are reused between members, so combine a bug tag with its member tag when
selecting one member's known defects.

## 2. Prerequisites

* JDK 21, Maven 3.9+, Git
* MySQL and the QA Training App running on `http://localhost:8080`
  (`curl http://localhost:8080/api/health` must show `UP`)
* Playwright Chromium browser, once per computer:
* Python 3 for the Member 3 evidence scripts; `openpyxl` is required to render the workbook
  report (`py -3 -m pip install openpyxl` in Windows PowerShell)

Run the commands below from the `qa-automation` directory. From the repository root, add
`-f qa-automation\pom.xml` after `mvn` (for example,
`mvn -f qa-automation\pom.xml test '-Dcucumber.filter.tags=@m5'`).

```
mvn test-compile
mvn exec:java -e "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.classpathScope=test" "-Dexec.args=install chromium"
```

The `chromium` argument is intentional; omitting it asks Playwright to install all supported browsers.

## 3. Run

```
mvn test                                          # everything
mvn test '-Dcucumber.filter.tags=@smoke'          # smoke set
mvn test '-Dcucumber.filter.tags=@m3'             # Member 3 API and UI, including known defects
mvn test '-Dcucumber.filter.tags=@m3 and not @known' # Member 3 gate, excluding known defects
mvn test '-Dcucumber.filter.tags=@m5 and not @known' # Member 5 gate, excluding known defects
mvn test '-Dcucumber.filter.tags=@m5'             # all Member 5 scenarios, including known defects
mvn test '-Dcucumber.filter.tags=@catalog225114N' # Member 1 plant-catalog suite
mvn test '-Dcucumber.filter.tags=not @known'      # the "gate": all except known bugs
mvn test '-Dcucumber.filter.tags=@known'          # only the known-bug scenarios
mvn test '-Dheadless=false'                       # watch the browser
mvn test '-DbaseUrl=http://other-host:8080'       # another server
mvn test '-Dcucumber.filter.tags=@m5 and @BUG-001' # Member 5 BUG-001 scenarios only
mvn test '-Dcucumber.filter.name=.*M5-API-002.*'  # run a specific test case
```

In PowerShell, quote the entire `-Dproperty=value` argument as shown above, not only the value.

Reports are written under `target/` when run from `qa-automation` (or `qa-automation/target/`
when run from the repository root):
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
  hooks/Hooks.java            starts/stops Playwright; saves a screenshot for each @ui scenario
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

Configure the Pipeline job to use `qa-automation/Jenkinsfile` as its SCM script path. It expects a
Windows agent with JDK 21 and Maven on `PATH`, the application/MySQL available on that agent, and
the Pipeline, JUnit, and HTML Publisher plugins. The `Jenkinsfile` stages are Checkout -> Check
application -> Gate tests (`not @known`) -> Known-bug tests (`@known`, may be unstable) -> reports
and screenshots archived. Start Jenkins on port 8081
(`java -jar jenkins.war --httpPort=8081`) because the app uses 8080.

## 7. Team

| Member | Index no. | Module |
|---|---|---|
| 1 | 225114N | Login, access control |
| 2 | 224202B | Dashboard, Categories |
| 3 | 224009N | Plants |
| 4 | 225106R | Sales, Buy Plant |
| 5 | 224219H | Users, Registration |
| 6 | 224085P | Catalog, Details, My Purchases |

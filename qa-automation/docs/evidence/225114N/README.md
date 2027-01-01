# 225114N Plant Catalog and Public API Access

This contribution implements the 15 API and 15 UI cases from `Member 1-225114N.xlsx`. It uses the Group 27 Maven project, Cucumber runner, RestAssured client and Playwright hooks.

## Configure

1. Use `qa-training-app.jar` from `IS4600_Group_Assignment_2026_Task3.zip` and extract it with the bundled `application.yml`.
2. Create an empty MySQL database such as `qa_catalog_225114n`. Configure the JAR's `application.yml` to use that database and a local account with access to it. Use a dedicated application instance and schema for this suite. Set `server.port` to a free port if 8080 is occupied.
3. Start the app from the JAR directory with `java -jar qa-training-app.jar`. Confirm `/api/health` reports both the application and database as `UP`. Open `/client/login`, `/admin/login`, and `/client/plants` and confirm they show the application UI. The suite uses the seed accounts already defined in the project's `Config.java`.
4. Install JDK 21 or later, Maven 3.9+, and Git. From the directory containing `pom.xml`, compile and install the Playwright version of Chromium.

```powershell
mvn test-compile
mvn exec:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.classpathScope=test" "-Dexec.args=install chromium"
```

## Run and archive

From `qa-automation` in PowerShell, run:

```powershell
.\scripts\run-catalog-225114N.ps1 -BaseUrl http://127.0.0.1:18080
```

This runs the API suite, the headed UI suite, and the combined suite. Each script invocation archives the HTML, JSON, Surefire results and any UI failure screenshots into separate directories under `docs/evidence/225114N/` with a timestamp. Use `-Runs api`, `-Runs ui` or `-Runs combined` for one suite. The base URL defaults to `http://localhost:8080`.

To run manually from the same directory, replace the base URL as needed. The shared runner writes its current reports to `target/`.

```powershell
mvn test "-Dcucumber.filter.tags=@catalog225114N and @api" "-DbaseUrl=http://127.0.0.1:18080"
mvn test "-Dcucumber.filter.tags=@catalog225114N and @ui" "-Dheadless=false" "-DbaseUrl=http://127.0.0.1:18080"
mvn test "-Dcucumber.filter.tags=@catalog225114N" "-DbaseUrl=http://127.0.0.1:18080"
```

Run serially against the dedicated schema. Each scenario checks that plants and categories are empty through the admin API before creating the workbook's four-plant or 13-plant catalog. Fixture names carry a scenario suffix that preserves the workbook search terms and ordering. The scenario uses IDs returned by the API and deletes only the records it created, with plants removed before their categories. An interrupted run can leave fixtures behind, in which case the next run will report the failed precondition. Use a new dedicated schema to resume when the leftover fixtures cannot be removed through the admin API.

`M1_UI_010` and `M1_UI_014` retain the repository's `@known @BUG-008` tags. The commands above include both scenarios.

See the [execution summary](execution-summary.md) for the results and individual evidence links.

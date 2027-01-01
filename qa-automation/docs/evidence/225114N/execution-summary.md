# 225114N execution summary

| Run | Catalog cases | Passed | Failed | Blocked or skipped |
| --- | ---: | ---: | ---: | ---: |
| API only | 15 | 15 | 0 | 0 |
| Headed UI only | 15 | 13 | 2 | 0 |
| **Combined** | **30** | **28** | **2** | **0** |

**Combined pass rate 93.33%.** These counts cover the 30 workbook scenarios. Surefire also reports 29 other group scenarios excluded by the combined tag filter.

## Defect and rerun

**BUG-008 reproduced in `M1_UI_010` and `M1_UI_014`.** The catalog showed a green “In Stock” badge for Fern Alpha at zero stock. Its Buy button was enabled, and clicking it opened the Buy Plant page. The screenshot of that page shows available stock of 0.

On the initial run, `M1_UI_001` and `M1_UI_015` also failed due to Java regex quoting passed to Chromium. The assertions were corrected to evaluate the rendered category and price in Java and to check badge presence in the card-details case, as specified in the workbook. Both cases passed in the headed UI and combined reruns. The first run remains archived locally in `20270101-150145-127`.

## Environment

- 1 January 2027, Asia/Colombo (UTC+05:30). Windows 11 x64, Oracle JDK 25.0.1 targeting Java 21, Maven 3.9.12, Git 2.53.0, MySQL 8.0.46, and Playwright 1.49.0 with Chromium 131.0.6778.33. The separate UI run used headed Chromium. The combined run used the project’s default headless mode.
- `qa-training-app.jar` from `IS4600_Group_Assignment_2026_Task3.zip`. SHA-256 `3827A86A5B5DAF03C43DFD9242AA177D6270783FE49E1F30F6035F32DC1212DE`.
- The Task 3 app ran at `http://127.0.0.1:18080` against the dedicated `qa_catalog_225114n` schema on a separate local MySQL instance on port 3307. `/api/health` reported application and database `UP`. `/client/login`, `/admin/login`, and `/client/plants` all served application HTML with HTTP 200. The older app on port 8080 returned HTTP 404 for those three routes.
- The dedicated schema started empty. A direct MySQL check after execution showed zero plants, zero categories, and zero sales.

## Reports and commands

`mvn test-compile` succeeded. The command files record the exact Maven arguments for each run. Maven exited with code 0 for API and code 1 for UI and combined because both reproduced `BUG-008`.

| Run | Cucumber HTML | Cucumber JSON | Surefire XML | Maven command |
| --- | --- | --- | --- | --- |
| api | [HTML](20270101-150607-663/api/cucumber-report.html) | [JSON](20270101-150607-663/api/cucumber.json) | [JUnit XML](20270101-150607-663/api/surefire-reports/TEST-com.group.RunCucumberTest.xml) | [Command](20270101-150607-663/api/command.txt) |
| ui | [HTML](20270101-150607-663/ui/cucumber-report.html) | [JSON](20270101-150607-663/ui/cucumber.json) | [JUnit XML](20270101-150607-663/ui/surefire-reports/TEST-com.group.RunCucumberTest.xml) | [Command](20270101-150607-663/ui/command.txt) |
| combined | [HTML](20270101-150607-663/combined/cucumber-report.html) | [JSON](20270101-150607-663/combined/cucumber.json) | [JUnit XML](20270101-150607-663/combined/surefire-reports/TEST-com.group.RunCucumberTest.xml) | [Command](20270101-150607-663/combined/command.txt) |

Open either the UI or combined HTML report in a browser and expand `M1_UI_010` and `M1_UI_014` to view the attached screenshots. The JSON reports also include the attachments. The standalone PNG files are in the local `screenshots/` folder for each run.

## Individual results

Titles and expected results come from `Member 1-225114N.xlsx`. Observations come from the final API-only and headed UI runs. The combined run confirmed every status below. Display names omit each scenario’s unique fixture suffix.

| Test ID | Test title | Type | Expected result | Actual result | Status | Failure reason |
| --- | --- | --- | --- | --- | --- | --- |
| M1_API_001 | Verify Guest can retrieve catalog plants when sending a request without a token | API | HTTP 200. success=true. `data.content` contains all four fixture plants in name ascending order. | HTTP 200, success=true. Fern Alpha, Fern Beta, Moss Gamma, Rose Delta. | Passed | — |
| M1_API_002 | Verify Guest can retrieve matching catalog plants when search uses a partial uppercase name | API | HTTP 200. success=true. `data.content` contains Fern Alpha and Fern Beta only. | HTTP 200, success=true. Fern Alpha, Fern Beta. | Passed | — |
| M1_API_003 | Verify Guest can retrieve an empty catalog when search matches no plant name | API | HTTP 200. success=true. `data.content`=[] | HTTP 200, success=true. The search returned an empty list. | Passed | — |
| M1_API_004 | Verify Guest can retrieve plants across sub-categories when filtering by main category ID | API | HTTP 200. success=true. `data.content` contains Fern Alpha, Fern Beta and Moss Gamma only. | HTTP 200, success=true. Fern Alpha, Fern Beta, Moss Gamma. | Passed | — |
| M1_API_005 | Verify Guest can retrieve only matching plants when filtering by sub-category ID | API | HTTP 200. success=true. `data.content` contains Fern Alpha and Fern Beta only. | HTTP 200, success=true. Fern Alpha, Fern Beta. | Passed | — |
| M1_API_006 | Verify Guest can retrieve plants in descending price order when specifying price sorting | API | HTTP 200. success=true. The name order is Rose Delta, Fern Alpha, Moss Gamma, Fern Beta. | HTTP 200, success=true. Rose Delta (150.00), Fern Alpha (120.50), Moss Gamma (90.00), Fern Beta (80.00). | Passed | — |
| M1_API_007 | Verify Guest can retrieve a default page of 12 plants when 13 plants exist | API | HTTP 200. success=true. `data.content` contains 12 records. | HTTP 200, success=true. Page 1 of 2 returned 12 records with size 12 and 13 total plants. | Passed | — |
| M1_API_008 | Verify Guest can retrieve one plant when requesting the minimum page size | API | HTTP 200. success=true. `data.content` contains only Fern Alpha. | HTTP 200, success=true. Page 1 with size 1 returned Fern Alpha only. | Passed | — |
| M1_API_009 | Verify Guest cannot retrieve a catalog page when requesting page zero | API | HTTP 400. success=false. Message = "Page must be 1 or greater". | HTTP 400, success=false. Page must be 1 or greater | Passed | — |
| M1_API_010 | Verify Guest cannot retrieve a catalog page when requesting size 101 | API | HTTP 400. success=false. Message = "Size must be between 1 and 100". | HTTP 400, success=false. Size must be between 1 and 100 | Passed | — |
| M1_API_011 | Verify Guest cannot retrieve a sorted catalog when specifying an unsupported sort field | API | HTTP 400. success=false. The message identifies invalid sortBy and allowed fields name and price. | HTTP 400, success=false. Invalid sortBy value. Allowed: name, price | Passed | — |
| M1_API_012 | Verify Guest cannot retrieve a sorted catalog when specifying an invalid sort direction | API | HTTP 400. success=false. Message = "Invalid sortDir value. Allowed: asc, desc". | HTTP 400, success=false. Invalid sortDir value. Allowed: asc, desc | Passed | — |
| M1_API_013 | Verify Guest can retrieve an empty catalog page when requesting a page beyond the last page | API | HTTP 200. success=true. `data.content`=[]. | HTTP 200, success=true. Page 2 returned an empty list. The catalog contained 4 plants on 1 page. | Passed | — |
| M1_API_014 | Verify Guest can retrieve main categories and their sub-categories when requesting catalog filters | API | HTTP 200. success=true. data includes Indoor with Ferns and Mosses, Outdoor with Roses. Main categories and sub-categories are sorted by name. | HTTP 200, success=true. Indoor (Ferns, Mosses), Outdoor (Roses), in the recorded order. | Passed | — |
| M1_API_015 | Verify Guest can retrieve catalog data when sending an invalid bearer token | API | HTTP 200. success=true. The same public catalog records are returned as for a Guest. | HTTP 200, success=true. The guest and invalid-token responses contained identical records in the same order. | Passed | — |
| M1_UI_001 | Verify Guest can view plant cards when opening the Plant Catalog | UI | Fern Alpha card shows its name, category, price, stock badge and Buy button. | Fern Alpha showed Indoor > Ferns, 120.50, a stock badge, and Buy. | Passed | — |
| M1_UI_002 | Verify Client can view matching plants when searching by partial name in uppercase | UI | Only Fern Alpha and Fern Beta are displayed. | Fern Alpha, Fern Beta. | Passed | — |
| M1_UI_003 | Verify Guest can see the empty result message when searching for a nonexistent plant | UI | "No plants found" is displayed. No plant cards appear. | “No plants found” appeared with 0 cards. | Passed | — |
| M1_UI_004 | Verify Guest can view plants from all sub-categories when selecting a main category | UI | Fern Alpha, Fern Beta and Moss Gamma appear. Rose Delta does not. | Fern Alpha, Fern Beta, Moss Gamma. | Passed | — |
| M1_UI_005 | Verify Guest can view only plants in a sub-category when selecting Ferns | UI | Only Fern Alpha and Fern Beta appear. | Fern Alpha, Fern Beta. | Passed | — |
| M1_UI_006 | Verify Guest can view plants in ascending name order when opening the catalog with default sorting | UI | Order: Fern Alpha, Fern Beta, Moss Gamma, Rose Delta. | Fern Alpha, Fern Beta, Moss Gamma, Rose Delta. | Passed | — |
| M1_UI_007 | Verify Client can view plants in descending price order when selecting Price descending | UI | Order: Rose Delta (150), Fern Alpha (120.50), Moss Gamma (90), Fern Beta (80). | Rose Delta (150.00), Fern Alpha (120.50), Moss Gamma (90.00), Fern Beta (80.00). | Passed | — |
| M1_UI_008 | Verify Guest can view 12 plants on the first page when 13 plants exist | UI | Exactly 12 cards appear on page 1. | Page 1 displayed 12 cards. | Passed | — |
| M1_UI_009 | Verify Guest can view the remaining plant when navigating to page 2 of a 13-plant catalog | UI | Only M1 Plant 13 appears. | Page 2 displayed only M1 Plant 13. | Passed | — |
| M1_UI_010 | Verify Client can see the red Out of Stock badge when a catalog plant has zero stock | UI | Red badge reads "Out of Stock". | The badge read “In Stock” on a green background (rgb(25, 135, 84)). | Failed | BUG-008. The catalog treated zero stock as in stock. |
| M1_UI_011 | Verify Client can see the orange Only 1 left badge when a catalog plant has one unit in stock | UI | Orange badge reads "Only 1 left". | The badge read “Only 1 left” on an orange background (rgb(253, 126, 20)). | Passed | — |
| M1_UI_012 | Verify Client can see the orange Only 4 left badge when a catalog plant has four units in stock | UI | Orange badge reads "Only 4 left". | The badge read “Only 4 left” on an orange background (rgb(253, 126, 20)). | Passed | — |
| M1_UI_013 | Verify Client can see the green In Stock badge when a catalog plant has five units in stock | UI | Green badge reads "In Stock". The badge omits the exact quantity. | The green badge read “In Stock” (rgb(25, 135, 84)) and omitted the quantity. | Passed | — |
| M1_UI_014 | Verify Client cannot select Buy when a catalog plant has zero stock | UI | Buy button is disabled. The Buy Plant page stays closed. | Buy was enabled and opened /client/plants/437/buy. | Failed | BUG-008. The catalog allowed Buy at zero stock. |
| M1_UI_015 | Verify Guest can see a price with two decimal places when a plant has a whole-number price | UI | Price is displayed as 80.00 (currency decoration if present). | Fern Beta displayed 80.00. | Passed | — |

# Member 3 | Admin Plant Management | 224009N

Run from qa-automation in PowerShell. Use Java 21, Maven, the Task 3 QA Training App on http://localhost:8080 with MySQL, and Playwright Chromium. The shared Config and TestContext provide login settings and a fresh admin token. Override the host with -DbaseUrl and the browser mode with -Dheadless. Check /api/health before running.

```powershell
mvn test-compile
mvn test '-Dcucumber.filter.tags=@m3 and @api'
py -3 scripts/member3_archive.py api-new
mvn test '-Dcucumber.filter.tags=@m3 and @ui' '-Dheadless=false'
py -3 scripts/member3_archive.py ui-new
mvn test '-Dcucumber.filter.tags=@m3'
py -3 scripts/member3_archive.py combined-new
```

The shared `@m3` tag is used for normal Member 3 test selection, consistent with the other
members' `@m<N>` tags. The additional `@member3_224009N` tag remains on these scenarios because
Member 3's evidence and fixture setup/cleanup hooks use it. Known application defects M3-API-004
and M3-UI-012 carry `@known` tags; use
`mvn test '-Dcucumber.filter.tags=@m3 and not @known'` to run the remaining Member 3 scenarios.

Run the archive command even if an assertion fails. Choose a fresh folder name each time. Python 3 copies the runner's HTML and JSON and converts Cucumber results to scenario-level JUnit XML. This excludes unrelated tests that Surefire lists as skipped. Raw artifacts live under target. Only share reviewed evidence under reports/member3_224009N. Network events are excluded from archived traces. Use the individual tag, for example `mvn test "-Dcucumber.filter.tags=@M3-API-010"`, to investigate a case.

## Fixtures and evidence

Run sequentially. Each scenario resolves M3Indoor, M3Ferns and M3Cacti via the admin API. Missing categories are created. Existing plants are left alone. A six-digit suffix is added to fixture names on collision, preserving the search substring and changing case only for the duplicate submission. IDs and the exact submitted JSON appear in per-case text files. Login payloads and headers are excluded. The sales fixture creates a sale of one unit and removes it before deleting the plant. Teardown processes owned IDs in reverse creation order. Check teardown failures before rerunning.

The source was Member3_224009N_TestCaseDocument.xlsx. The two local copies had identical cell values. The requested filename with (1) was unavailable. Previous manual actual results are excluded from scoring. Reports use local Sri Lanka time and count each original ID once in the combined run.
## Report review

The final submission folders are api, ui and combined. The diagnostics folder preserves two superseded headed attempts. The first checked an ungrouped price string. The second lost access to a POST body during navigation. Both were corrected. The combined run used suffixes for Fiddle Leaf and Max Price because those names were occupied during that run. The two leftover plants and their categories were removed through the API after verifying IDs, names and values.

The reviewed workbook and Markdown renderer uses Python 3 and openpyxl. If openpyxl is not
installed, install it with `py -3 -m pip install openpyxl`. Run the renderer against the original
assignment workbook from qa-automation with the command below. It targets the combined folder and
stops if the failed IDs change. Review the narrative observations and defect evidence again before
reusing the renderer for a different build.

```powershell
py -3 scripts/member3_report.py "$HOME\Downloads\Member3_224009N_TestCaseDocument.xlsx"
```

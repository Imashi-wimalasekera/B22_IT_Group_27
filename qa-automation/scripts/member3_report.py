"""Render the reviewed 224009N run. Stop if a new failure needs triage."""
import sys
from pathlib import Path
from datetime import datetime, timezone, timedelta
from xml.etree import ElementTree as ET
from openpyxl import Workbook, load_workbook
from openpyxl.styles import Alignment, Font, PatternFill
from openpyxl.utils import get_column_letter

root = Path("reports/member3_224009N")
source = {r[0]: r for r in load_workbook(sys.argv[1]).active.values if str(r[0]).startswith("M3-")}
tests = {t.get("name"): t for t in ET.parse(root / "combined/junit.xml").getroot()}
assert len(source) == len(tests) == 30 and source.keys() == tests.keys()
failed = {k for k,t in tests.items() if t.find("failure") is not None}
assert failed == {"M3-API-004", "M3-UI-012"}, "Review new outcomes before publishing"
notes = {
    "API": [
        "201. Snake Plant persisted at 12.50 with quantity 10 and lowStock false.",
        "201. Numeric 10.500 accepted as 10.50 with quantity 3 and lowStock true.",
        "400. Price limit error returned. No additional record.",
        "201. The API created M3 Zero Price at 0.00. Search found the saved record before cleanup.",
        "400. Validation failed with all four required field errors.",
        "400. Only the price type error was returned.",
        "400. Only the greater-than-zero error was returned.",
        "400. The main category was rejected. No plant was added.",
        "409. Uppercase duplicate rejected. Matching record count stayed unchanged.",
        "200. Plant updated successfully. GET confirmed M3 Rubber Tree, 15.00 and quantity 8.",
        "200. Deleted without a data field. GET returned 404 Plant not found.",
        "409. Sales restriction message matched. GET returned 200 for the same plant.",
        "400. Size must be between 1 and 100.",
        "200. Snake Plant appeared and every returned name contained snake ignoring case.",
        "200. Both fixtures appeared in their subcategories. Every parent was M3Indoor."
    ],
    "UI": [
        "Creation notice and list redirect confirmed. Fiddle Leaf showed M3Ferns, 12.50 and 10.",
        "All four field errors appeared. Form stayed open and count was unchanged.",
        "Name length message appeared for 26 characters. No record added.",
        "Lowercase duplicate rejected below Name. No duplicate added.",
        "Price limit message appeared. No record added.",
        "Creation succeeded. Max Price displayed as 10,000.00 with quantity 1.",
        "Decimal precision message appeared. No record added.",
        "Negative quantity message appeared. No record added.",
        "Options matched the subcategory API including M3Ferns and M3Cacti. M3Indoor was excluded.",
        "Aloe Vera values loaded correctly. Update notice and 30.00 confirmed on the list.",
        "Plant not found was visible. The edit form was hidden.",
        "Both rows showed Low. M3 Five Stock had quantity 5 and the API reported lowStock false.",
        "Confirmed deletion in the modal. Success notice appeared, row disappeared and GET returned 404.",
        "Confirmed the modal. Sales restriction appeared and the plant remained in the list.",
        "M3Indoor filter showed Fiddle Leaf in M3Ferns and Aloe Vera in M3Cacti."
    ]
}
book = Workbook()
summary = book.active
summary.title = "Summary"
sheet = book.create_sheet("Execution")
sheet.append(["Test Case ID","Test Case Title","Test Type","Expected Result","Actual Result","Execution Status",
              "Execution Duration (s)","Execution Date (Sri Lanka)","Defect ID","Evidence File Path","Tester"])
summary.append(["224009N","Total","Executed","Passed","Failed","Blocked","Not executed","Pass rate"])
lines = ["# Member 3 | 224009N | Admin Plant Management", "",
         "The combined run counts each ID once. Pass rate equals passed divided by executed. Durations include hooks.",
         "", "| Suite | Total | Executed | Passed | Failed | Blocked | Not executed | Pass rate |",
         "|---|---:|---:|---:|---:|---:|---:|---:|"]
for suite in ("API","UI","Overall"):
    keys = [k for k in tests if suite in k or suite == "Overall"]
    n = len(keys)
    f = len(failed.intersection(keys))
    row = [suite,n,n,n-f,f,0,0,(n-f)/n]
    summary.append(row)
    summary.cell(summary.max_row,8).number_format = "0.00%"
    lines.append("| " + " | ".join(map(str,row[:-1])) + f" | {row[-1]:.2%} |")
lines += ["", "The initial headed run also flagged the thousands separator on UI-006. The final check enforces the amount with US grouping and two decimal places. API-010 returned the expected update message.",
          "", "See [defects](Defects.md), [combined HTML](combined/cucumber-report.html), [API HTML](api/cucumber-report.html) and [headed UI HTML](ui/cucumber-report.html).",
          "", "| ID | Status | Observed result | Seconds | Local start | Evidence |","|---|---|---|---:|---|---|"]
for key,t in sorted(tests.items()):
    _,kind,num = key.split("-")
    status = "Failed" if key in failed else "Passed"
    defect = {"M3-API-004":"BUG-012","M3-UI-012":"BUG-013"}.get(key,"")
    start = datetime.fromisoformat(t.get("timestamp").replace("Z","+00:00")).astimezone(
        timezone(timedelta(hours=5, minutes=30))).strftime("%Y-%m-%d %H:%M:%S")
    duration = round(float(t.get("time")),3)
    path = "combined/" + key + (".png" if kind == "UI" else ".txt")
    assert (root/path).is_file()
    actual = notes[kind][int(num)-1]
    sheet.append([key,source[key][1],kind,source[key][6],actual,status,duration,start,defect,path,"224009N"])
    sheet.cell(sheet.max_row,10).hyperlink = path
    lines.append(f"| {key} | {status} | {actual} | {duration} | {start} | [Open]({path}) |")
for ws,widths in [(summary,[18,12,14,12,12,12,17,14]),(sheet,[19,44,11,56,48,16,16,23,13,33,13])]:
    for col,w in enumerate(widths,1):
        ws.column_dimensions[get_column_letter(col)].width = w
    ws.freeze_panes = "B2"
    ws.sheet_view.showGridLines = False
    for i,row in enumerate(ws.rows,1):
        ws.row_dimensions[i].height = 36 if i == 1 or ws == summary else 142
        for c in row:
            bg = "153751" if i == 1 else ("EFF6FA" if i%2 == 0 else "FFFFFF")
            if c.value in ("Failed","Passed"):
                bg = "FFD9D4" if c.value == "Failed" else "D5F5E7"
            c.fill = PatternFill("solid",fgColor=bg)
            c.font = Font(name="Calibri",size=11,bold=i==1 or c.column==1,color="FFFFFF" if i==1 else "163956")
            c.alignment = Alignment(wrap_text=True,vertical="center")
sheet.auto_filter.ref = sheet.dimensions
summary["A7"] = "Pass rate uses passed / executed. Combined run only. See Execution for evidence."
summary.merge_cells("A7:H7")
book.save(root/"Member3_224009N_Test_Execution_Report.xlsx")
(root/"Member3_224009N_Test_Execution_Summary.md").write_text("\n".join(lines)+"\n",encoding="utf8")

# Member 3 | 224009N | Admin Plant Management

The combined run counts each ID once. Pass rate equals passed divided by executed. Durations include hooks.

| Suite | Total | Executed | Passed | Failed | Blocked | Not executed | Pass rate |
|---|---:|---:|---:|---:|---:|---:|---:|
| API | 15 | 15 | 14 | 1 | 0 | 0 | 93.33% |
| UI | 15 | 15 | 14 | 1 | 0 | 0 | 93.33% |
| Overall | 30 | 30 | 28 | 2 | 0 | 0 | 93.33% |

The initial headed run also flagged the thousands separator on UI-006. The final check enforces the amount with US grouping and two decimal places. API-010 returned the expected update message.

See [defects](Defects.md), [combined HTML](combined/cucumber-report.html), [API HTML](api/cucumber-report.html) and [headed UI HTML](ui/cucumber-report.html).

| ID | Status | Observed result | Seconds | Local start | Evidence |
|---|---|---|---:|---|---|
| M3-API-001 | Passed | 201. Snake Plant persisted at 12.50 with quantity 10 and lowStock false. | 2.544 | 2027-01-01 17:27:31 | [Open](combined/M3-API-001.txt) |
| M3-API-002 | Passed | 201. Numeric 10.500 accepted as 10.50 with quantity 3 and lowStock true. | 0.329 | 2027-01-01 17:27:34 | [Open](combined/M3-API-002.txt) |
| M3-API-003 | Passed | 400. Price limit error returned. No additional record. | 0.292 | 2027-01-01 17:27:34 | [Open](combined/M3-API-003.txt) |
| M3-API-004 | Failed | 201. The API created M3 Zero Price at 0.00. Search found the saved record before cleanup. | 0.34 | 2027-01-01 17:27:34 | [Open](combined/M3-API-004.txt) |
| M3-API-005 | Passed | 400. Validation failed with all four required field errors. | 0.21 | 2027-01-01 17:27:35 | [Open](combined/M3-API-005.txt) |
| M3-API-006 | Passed | 400. Only the price type error was returned. | 0.321 | 2027-01-01 17:27:35 | [Open](combined/M3-API-006.txt) |
| M3-API-007 | Passed | 400. Only the greater-than-zero error was returned. | 0.281 | 2027-01-01 17:27:35 | [Open](combined/M3-API-007.txt) |
| M3-API-008 | Passed | 400. The main category was rejected. No plant was added. | 0.258 | 2027-01-01 17:27:35 | [Open](combined/M3-API-008.txt) |
| M3-API-009 | Passed | 409. Uppercase duplicate rejected. Matching record count stayed unchanged. | 0.254 | 2027-01-01 17:27:36 | [Open](combined/M3-API-009.txt) |
| M3-API-010 | Passed | 200. Plant updated successfully. GET confirmed M3 Rubber Tree, 15.00 and quantity 8. | 0.242 | 2027-01-01 17:27:36 | [Open](combined/M3-API-010.txt) |
| M3-API-011 | Passed | 200. Deleted without a data field. GET returned 404 Plant not found. | 0.219 | 2027-01-01 17:27:36 | [Open](combined/M3-API-011.txt) |
| M3-API-012 | Passed | 409. Sales restriction message matched. GET returned 200 for the same plant. | 0.255 | 2027-01-01 17:27:36 | [Open](combined/M3-API-012.txt) |
| M3-API-013 | Passed | 400. Size must be between 1 and 100. | 0.096 | 2027-01-01 17:27:37 | [Open](combined/M3-API-013.txt) |
| M3-API-014 | Passed | 200. Snake Plant appeared and every returned name contained snake ignoring case. | 0.293 | 2027-01-01 17:27:37 | [Open](combined/M3-API-014.txt) |
| M3-API-015 | Passed | 200. Both fixtures appeared in their subcategories. Every parent was M3Indoor. | 0.259 | 2027-01-01 17:27:37 | [Open](combined/M3-API-015.txt) |
| M3-UI-001 | Passed | Creation notice and list redirect confirmed. Fiddle Leaf showed M3Ferns, 12.50 and 10. | 10.413 | 2027-01-01 17:27:37 | [Open](combined/M3-UI-001.png) |
| M3-UI-002 | Passed | All four field errors appeared. Form stayed open and count was unchanged. | 1.825 | 2027-01-01 17:27:48 | [Open](combined/M3-UI-002.png) |
| M3-UI-003 | Passed | Name length message appeared for 26 characters. No record added. | 2.046 | 2027-01-01 17:27:50 | [Open](combined/M3-UI-003.png) |
| M3-UI-004 | Passed | Lowercase duplicate rejected below Name. No duplicate added. | 1.752 | 2027-01-01 17:27:52 | [Open](combined/M3-UI-004.png) |
| M3-UI-005 | Passed | Price limit message appeared. No record added. | 1.784 | 2027-01-01 17:27:53 | [Open](combined/M3-UI-005.png) |
| M3-UI-006 | Passed | Creation succeeded. Max Price displayed as 10,000.00 with quantity 1. | 2.091 | 2027-01-01 17:27:55 | [Open](combined/M3-UI-006.png) |
| M3-UI-007 | Passed | Decimal precision message appeared. No record added. | 1.796 | 2027-01-01 17:27:57 | [Open](combined/M3-UI-007.png) |
| M3-UI-008 | Passed | Negative quantity message appeared. No record added. | 1.8 | 2027-01-01 17:27:59 | [Open](combined/M3-UI-008.png) |
| M3-UI-009 | Passed | Options matched the subcategory API including M3Ferns and M3Cacti. M3Indoor was excluded. | 1.696 | 2027-01-01 17:28:01 | [Open](combined/M3-UI-009.png) |
| M3-UI-010 | Passed | Aloe Vera values loaded correctly. Update notice and 30.00 confirmed on the list. | 2.218 | 2027-01-01 17:28:03 | [Open](combined/M3-UI-010.png) |
| M3-UI-011 | Passed | Plant not found was visible. The edit form was hidden. | 1.489 | 2027-01-01 17:28:05 | [Open](combined/M3-UI-011.png) |
| M3-UI-012 | Failed | Both rows showed Low. M3 Five Stock had quantity 5 and the API reported lowStock false. | 7.425 | 2027-01-01 17:28:06 | [Open](combined/M3-UI-012.png) |
| M3-UI-013 | Passed | Confirmed deletion in the modal. Success notice appeared, row disappeared and GET returned 404. | 2.819 | 2027-01-01 17:28:14 | [Open](combined/M3-UI-013.png) |
| M3-UI-014 | Passed | Confirmed the modal. Sales restriction appeared and the plant remained in the list. | 2.94 | 2027-01-01 17:28:17 | [Open](combined/M3-UI-014.png) |
| M3-UI-015 | Passed | M3Indoor filter showed Fiddle Leaf in M3Ferns and Aloe Vera in M3Cacti. | 1.821 | 2027-01-01 17:28:20 | [Open](combined/M3-UI-015.png) |

# Admin Plant Management defects | 224009N

The identifiers follow the repository's existing bug tags. Severity and priority are proposed for triage.

## BUG-012 | M3-API-004 | Zero price accepted

**Severity High. Priority High.** A zero-price record can be persisted through the admin API.

1. Authenticate as admin and resolve the M3Ferns subcategory ID.
2. POST /api/admin/plants with name M3 Zero Price, the subcategory ID, price 0 and quantity 5.
3. Search for the submitted name before teardown.

**Expected** HTTP 400 with the price error "Price must be greater than 0" and no new plant.

**Actual** HTTP 201 with success true and "Plant created successfully". Search returned the new record at price zero. Teardown deleted it.

[Request, response, search and cleanup](combined/M3-API-004.txt)

## BUG-013 | M3-UI-012 | Low badge at the stock threshold

**Severity Medium. Priority Medium.** The list incorrectly flags stock at the threshold.

1. Create M3 Low Four and M3 Five Stock under M3Ferns with quantities 4 and 5.
2. Sign in as admin, open /admin/plants and search for M3.
3. Compare the Low badges on both rows.

**Expected** Only quantity 4 has a Low badge.

**Actual** The list shows Low for both rows. The creation API returned lowStock false for quantity 5.

[Browser screenshot](combined/M3-UI-012.png) | [Trace](combined/M3-UI-012.zip) | [Fixture responses](combined/M3-UI-012.txt)

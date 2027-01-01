@catalog225114N @api
Feature: Plant Catalog and Public API Access for 225114N

  @M1_API_001
  Scenario: M1_API_001 Verify Guest can retrieve catalog plants when sending a request without a token
    Given the isolated 225114N four-plant catalog
    When a guest requests the 225114N public plants without parameters
    Then the response status is 200
    And the 225114N response reports success
    And the 225114N public plants are in order "Fern Alpha, Fern Beta, Moss Gamma, Rose Delta"

  @M1_API_002
  Scenario: M1_API_002 Verify Guest can retrieve matching catalog plants when search uses a partial uppercase name
    Given the isolated 225114N four-plant catalog
    When a guest requests the 225114N public plants with these parameters
      | search | FERN |
    Then the response status is 200
    And the 225114N response reports success
    And the 225114N public plants are exactly "Fern Alpha, Fern Beta"

  @M1_API_003
  Scenario: M1_API_003 Verify Guest can retrieve an empty catalog when search matches no plant name
    Given the isolated 225114N four-plant catalog
    When a guest requests the 225114N public plants with these parameters
      | search | m1_no_match_937 |
    Then the response status is 200
    And the 225114N response reports success
    And the 225114N public plant page contains 0 records

  @M1_API_004
  Scenario: M1_API_004 Verify Guest can retrieve plants across sub-categories when filtering by main category ID
    Given the isolated 225114N four-plant catalog
    When a guest requests the 225114N public plants in category "Indoor"
    Then the response status is 200
    And the 225114N response reports success
    And the 225114N public plants are exactly "Fern Alpha, Fern Beta, Moss Gamma"

  @M1_API_005
  Scenario: M1_API_005 Verify Guest can retrieve only matching plants when filtering by sub-category ID
    Given the isolated 225114N four-plant catalog
    When a guest requests the 225114N public plants in category "Ferns"
    Then the response status is 200
    And the 225114N response reports success
    And the 225114N public plants are exactly "Fern Alpha, Fern Beta"

  @M1_API_006
  Scenario: M1_API_006 Verify Guest can retrieve plants in descending price order when specifying price sorting
    Given the isolated 225114N four-plant catalog
    When a guest requests the 225114N public plants with these parameters
      | sortBy  | price |
      | sortDir | desc  |
    Then the response status is 200
    And the 225114N response reports success
    And the 225114N public plants are in order "Rose Delta, Fern Alpha, Moss Gamma, Fern Beta"
    And the 225114N public plant prices descend as "150.00, 120.50, 90.00, 80.00"

  @M1_API_007
  Scenario: M1_API_007 Verify Guest can retrieve a default page of 12 plants when 13 plants exist
    Given the isolated 225114N thirteen-plant catalog
    When a guest requests the 225114N public plants without parameters
    Then the response status is 200
    And the 225114N response reports success
    And the 225114N public plant page contains 12 records
    And the 225114N public plant response is page 1 of 2 with size 12 and 13 total plants

  @M1_API_008
  Scenario: M1_API_008 Verify Guest can retrieve one plant when requesting the minimum page size
    Given the isolated 225114N four-plant catalog
    When a guest requests the 225114N public plants with these parameters
      | page | 1 |
      | size | 1 |
    Then the response status is 200
    And the 225114N response reports success
    And the 225114N public plants are exactly "Fern Alpha"
    And the 225114N public plant response is page 1 of 4 with size 1 and 4 total plants

  @M1_API_009
  Scenario: M1_API_009 Verify Guest cannot retrieve a catalog page when requesting page zero
    Given the isolated 225114N four-plant catalog
    When a guest requests the 225114N public plants with these parameters
      | page | 0 |
    Then the response status is 400
    And the 225114N response reports failure
    And the response message is "Page must be 1 or greater"

  @M1_API_010
  Scenario: M1_API_010 Verify Guest cannot retrieve a catalog page when requesting size 101
    Given the isolated 225114N four-plant catalog
    When a guest requests the 225114N public plants with these parameters
      | size | 101 |
    Then the response status is 400
    And the 225114N response reports failure
    And the response message is "Size must be between 1 and 100"

  @M1_API_011
  Scenario: M1_API_011 Verify Guest cannot retrieve a sorted catalog when specifying an unsupported sort field
    Given the isolated 225114N four-plant catalog
    When a guest requests the 225114N public plants with these parameters
      | sortBy | stock |
    Then the response status is 400
    And the 225114N response reports failure
    And the response message is "Invalid sortBy value. Allowed: name, price"

  @M1_API_012
  Scenario: M1_API_012 Verify Guest cannot retrieve a sorted catalog when specifying an invalid sort direction
    Given the isolated 225114N four-plant catalog
    When a guest requests the 225114N public plants with these parameters
      | sortDir | up |
    Then the response status is 400
    And the 225114N response reports failure
    And the response message is "Invalid sortDir value. Allowed: asc, desc"

  @M1_API_013
  Scenario: M1_API_013 Verify Guest can retrieve an empty catalog page when requesting a page beyond the last page
    Given the isolated 225114N four-plant catalog
    When a guest requests the 225114N public plants with these parameters
      | page | 2  |
      | size | 12 |
    Then the response status is 200
    And the 225114N response reports success
    And the 225114N public plant page contains 0 records

  @M1_API_014
  Scenario: M1_API_014 Verify Guest can retrieve main categories and their sub-categories when requesting catalog filters
    Given the isolated 225114N four-plant catalog
    When a guest requests the 225114N public categories
    Then the response status is 200
    And the 225114N response reports success
    And the 225114N public category hierarchy is alphabetical
      | Indoor  | Ferns, Mosses |
      | Outdoor | Roses        |

  @M1_API_015
  Scenario: M1_API_015 Verify Guest can retrieve catalog data when sending an invalid bearer token
    Given the isolated 225114N four-plant catalog
    When the 225114N public plants are requested as a guest and with bearer token "m1-invalid-token"
    Then the response status is 200
    And the 225114N response reports success
    And the 225114N public plant records equal the guest response

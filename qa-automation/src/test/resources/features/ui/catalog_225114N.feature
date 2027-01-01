@catalog225114N @ui
Feature: Plant Catalog browser access for 225114N

  @M1_UI_001
  Scenario: M1_UI_001 Verify Guest can view plant cards when opening the Plant Catalog
    Given the isolated 225114N four-plant catalog
    When the 225114N catalog page is opened
    Then the 225114N card for "Fern Alpha" shows category "Ferns", price "120.50", a stock badge and Buy

  @M1_UI_002
  Scenario: M1_UI_002 Verify Client can view matching plants when searching by partial name in uppercase
    Given the isolated 225114N four-plant catalog
    And the client is logged in
    When the 225114N catalog page is opened
    And the 225114N catalog search is submitted for "FERN"
    Then the 225114N catalog cards show only "Fern Alpha, Fern Beta"

  @M1_UI_003
  Scenario: M1_UI_003 Verify Guest can see the empty result message when searching for a nonexistent plant
    Given the isolated 225114N four-plant catalog
    When the 225114N catalog page is opened
    And the 225114N catalog search is submitted for "m1_no_match_937"
    Then the 225114N catalog shows the empty result "No plants found"

  @M1_UI_004
  Scenario: M1_UI_004 Verify Guest can view plants from all sub-categories when selecting a main category
    Given the isolated 225114N four-plant catalog
    When the 225114N catalog page is opened
    And the 225114N catalog is filtered by "Indoor"
    Then the 225114N catalog cards show only "Fern Alpha, Fern Beta, Moss Gamma"

  @M1_UI_005
  Scenario: M1_UI_005 Verify Guest can view only plants in a sub-category when selecting Ferns
    Given the isolated 225114N four-plant catalog
    When the 225114N catalog page is opened
    And the 225114N catalog is filtered by "Ferns"
    Then the 225114N catalog cards show only "Fern Alpha, Fern Beta"

  @M1_UI_006
  Scenario: M1_UI_006 Verify Guest can view plants in ascending name order when opening the catalog with default sorting
    Given the isolated 225114N four-plant catalog
    When the 225114N catalog page is opened
    Then the 225114N catalog cards are in order "Fern Alpha, Fern Beta, Moss Gamma, Rose Delta"

  @M1_UI_007
  Scenario: M1_UI_007 Verify Client can view plants in descending price order when selecting Price descending
    Given the isolated 225114N four-plant catalog
    And the client is logged in
    When the 225114N catalog page is opened
    And the 225114N catalog sort is changed to "Price (high to low)"
    Then the 225114N catalog cards are in order "Rose Delta, Fern Alpha, Moss Gamma, Fern Beta"
    And the 225114N catalog prices are in order "150.00, 120.50, 90.00, 80.00"

  @M1_UI_008
  Scenario: M1_UI_008 Verify Guest can view 12 plants on the first page when 13 plants exist
    Given the isolated 225114N thirteen-plant catalog
    When the 225114N catalog page is opened
    Then the 225114N catalog page 1 shows 12 cards

  @M1_UI_009
  Scenario: M1_UI_009 Verify Guest can view the remaining plant when navigating to page 2 of a 13-plant catalog
    Given the isolated 225114N thirteen-plant catalog
    When the 225114N catalog page is opened
    And page 2 is selected in the 225114N catalog
    Then the 225114N catalog page 2 shows 1 card
    And the 225114N catalog cards show only "M1 Plant 13"

  @M1_UI_010 @known @BUG-008
  Scenario: M1_UI_010 Verify Client can see the red Out of Stock badge when a catalog plant has zero stock
    Given the isolated 225114N four-plant catalog
    And the client is logged in
    When the 225114N catalog page is opened
    Then the 225114N stock badge for "Fern Alpha" is red and reads "Out of Stock"

  @M1_UI_011
  Scenario: M1_UI_011 Verify Client can see the orange Only 1 left badge when a catalog plant has one unit in stock
    Given the isolated 225114N four-plant catalog
    And the client is logged in
    When the 225114N catalog page is opened
    Then the 225114N stock badge for "Fern Beta" is orange and reads "Only 1 left"

  @M1_UI_012
  Scenario: M1_UI_012 Verify Client can see the orange Only 4 left badge when a catalog plant has four units in stock
    Given the isolated 225114N four-plant catalog
    And the client is logged in
    When the 225114N catalog page is opened
    Then the 225114N stock badge for "Moss Gamma" is orange and reads "Only 4 left"

  @M1_UI_013
  Scenario: M1_UI_013 Verify Client can see the green In Stock badge when a catalog plant has five units in stock
    Given the isolated 225114N four-plant catalog
    And the client is logged in
    When the 225114N catalog page is opened
    Then the 225114N stock badge for "Rose Delta" is green and reads "In Stock"

  @M1_UI_014 @known @BUG-008
  Scenario: M1_UI_014 Verify Client cannot select Buy when a catalog plant has zero stock
    Given the isolated 225114N four-plant catalog
    And the client is logged in
    When the 225114N catalog page is opened
    And Buy is attempted on the 225114N card for "Fern Alpha"
    Then the 225114N catalog stays on the same page with Buy disabled for "Fern Alpha"

  @M1_UI_015
  Scenario: M1_UI_015 Verify Guest can see a price with two decimal places when a plant has a whole-number price
    Given the isolated 225114N four-plant catalog
    When the 225114N catalog page is opened
    Then the 225114N catalog price for "Fern Beta" is displayed as "80.00"

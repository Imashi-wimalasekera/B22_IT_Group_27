@ui @member3_224009N @member3 @m3 @regression
Feature: M3 Plant Management pages (SRS 6.4)

  @M3-UI-001
  Scenario: Admin adds a plant with valid details and a one-decimal price
    Given the admin plant categories exist
    And the admin is logged in
    When the admin opens the Add Plant page
    And the admin adds a valid plant priced at "12.5" with quantity 10
    Then the Plants page shows "Plant created successfully"
    And the Plants page shows the created plant with price "12.50" and quantity 10

  @M3-UI-002
  Scenario: Empty Add Plant form shows required field messages
    Given the admin plant categories exist
    And the admin is logged in
    When the admin opens the Add Plant page
    And the admin saves the plant form without filling it
    Then the Add Plant page shows each required plant field error
    And no additional plant was saved

  @M3-UI-003
  Scenario: Plant names longer than 25 characters are rejected
    Given the admin plant categories exist
    And the admin is logged in
    When the admin opens the Add Plant page
    And the admin adds a plant named "ABCDEFGHIJKLMNOPQRSTUVWXYZ" priced at "10.00" with quantity 5
    Then the plant name validation message is "Plant name must be between 3 and 25 characters"
    And no additional plant was saved

  @M3-UI-004
  Scenario: Plant names are unique regardless of letter case
    Given the admin plant categories exist
    And a plant exists for the duplicate name check
    And the admin is logged in
    When the admin opens the Add Plant page
    And the admin submits the duplicate plant name in lower case
    Then the plant name validation message is "Plant name already exists"
    And no additional plant was saved

  @M3-UI-005
  Scenario: Prices above 10000.00 are rejected
    Given the admin plant categories exist
    And the admin is logged in
    When the admin opens the Add Plant page
    And the admin adds a plant named "M3 Too Costly" priced at "10000.01" with quantity 5
    Then the plant price validation message is "Price cannot exceed 10000.00"
    And no additional plant was saved

  @M3-UI-006
  Scenario: A plant can be added at the maximum price
    Given the admin plant categories exist
    And the admin is logged in
    When the admin opens the Add Plant page
    And the admin adds a valid plant priced at "10000.00" with quantity 1
    Then the Plants page shows "Plant created successfully"
    And the Plants page shows the created plant with price "10000.00" and quantity 1

  @M3-UI-007
  Scenario: Prices with more than two significant decimal places are rejected
    Given the admin plant categories exist
    And the admin is logged in
    When the admin opens the Add Plant page
    And the admin adds a plant named "M3 Decimal Test" priced at "12.345" with quantity 5
    Then the plant price validation message is "Price can have at most 2 decimal places"
    And no additional plant was saved

  @M3-UI-008
  Scenario: Negative plant quantities are rejected
    Given the admin plant categories exist
    And the admin is logged in
    When the admin opens the Add Plant page
    And the admin adds a plant named "M3 Negative Qty" priced at "10.00" with quantity -1
    Then the plant quantity validation message is "Quantity cannot be negative"
    And no additional plant was saved

  @M3-UI-009
  Scenario: The Add Plant category dropdown contains sub-categories but not main categories
    Given the admin plant categories exist
    And the admin is logged in
    When the admin opens the Add Plant page
    Then the category dropdown contains both sub-categories but not the main category

  @M3-UI-010
  Scenario: Admin can update a plant price
    Given the admin plant categories exist
    And a plant exists for the update check
    And the admin is logged in
    When the admin edits that plant and changes its price to "30"
    Then the Plants page shows "Plant updated successfully"
    And the Plants page shows the updated plant price "30.00"

  @M3-UI-011
  Scenario: Editing an unknown plant displays Plant not found
    Given the admin is logged in
    When the admin opens the edit page for a missing plant
    Then the page displays "Plant not found" without a plant edit form

  @known @BUG-013 @M3-UI-012
  Scenario: Low stock badge is shown below five but not at five
    Given the admin plant categories exist
    And plants exist with quantities 4 and 5
    And the admin is logged in
    When the admin opens the Plants page
    Then only the plant with quantity 4 shows the Low badge

  @M3-UI-013
  Scenario: Deleting an unsold plant requires confirmation and removes it
    Given the admin plant categories exist
    And an unsold plant exists for deletion
    And the admin is logged in
    When the admin deletes that plant and confirms
    Then the Plants page shows "Plant deleted successfully"
    And the deleted plant is absent from the plant list

  @M3-UI-014
  Scenario: A plant with sales records cannot be deleted
    Given the admin plant categories exist
    And a plant with a sale exists for deletion
    And the admin is logged in
    When the admin deletes that plant and confirms
    Then the Plants page shows "Plant cannot be deleted because it has sales records."
    And the plant remains in the plant list

  @M3-UI-015
  Scenario: Filtering by a main category shows plants from all its sub-categories
    Given the admin plant categories exist
    And plants exist in both admin plant sub-categories
    And the admin is logged in
    When the admin selects the main category filter
    Then both sub-category plants are listed

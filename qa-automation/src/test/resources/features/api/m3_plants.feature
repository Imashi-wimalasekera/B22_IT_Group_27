@api @member3_224009N @member3 @m3 @regression
Feature: M3 Plant Management API (SRS 6.4)

  @M3-API-001
  Scenario: Creating a plant accepts a price with one decimal place
    Given the admin plant categories exist
    When the admin creates a plant with the workbook name, price 12.5, and quantity 10
    Then the response status is 201
    And the plant success flag is true
    And the plant response contains the submitted plant details
    And the response message is "Plant created successfully"

  @M3-API-002
  Scenario: Creating a plant accepts a price with trailing zero decimals
    Given the admin plant categories exist
    When the admin creates a plant with a trailing-zero price
    Then the response status is 201
    And the plant success flag is true
    And the plant response contains the submitted plant details
    And the response message is "Plant created successfully"

  @M3-API-003
  Scenario: Creating a plant rejects a price above the maximum
    Given the admin plant categories exist
    When the admin creates a plant with price 10000.01
    Then the response status is 400
    And the plant success flag is false
    And the response error for "price" is "Price cannot exceed 10000.00"
    And the response message is "Validation failed"
    And no additional plant was saved

  @known @BUG-012 @M3-API-004
  Scenario: Creating a plant rejects a price of zero
    Given the admin plant categories exist
    When the admin creates a plant with price 0
    Then the response status is 400
    And the plant success flag is false
    And the response error for "price" is "Price must be greater than 0"
    And the response message is "Validation failed"
    And no additional plant was saved

  @M3-API-005
  Scenario: Creating a plant with an empty body reports each required field
    When the admin creates a plant with an empty request body
    Then the response status is 400
    And the plant success flag is false
    And the plant response has all required field errors
    And the response message is "Validation failed"
    And no additional plant was saved

  @M3-API-006
  Scenario: A price type error is reported before a short plant name error
    Given the admin plant categories exist
    When the admin creates a plant with a text price and a short name
    Then the response status is 400
    And the plant success flag is false
    And the response error for "price" is "Price must be a number"
    And the response does not contain a name error
    And the response message is "Validation failed"
    And no additional plant was saved

  @M3-API-007
  Scenario: A negative price is reported before its decimal format error
    Given the admin plant categories exist
    When the admin creates a plant with price -5.123
    Then the response status is 400
    And the plant success flag is false
    And the response error for "price" is "Price must be greater than 0"
    And the response message is "Validation failed"
    And no additional plant was saved

  @M3-API-008
  Scenario: Creating a plant rejects a main category
    Given the admin plant categories exist
    When the admin creates a plant under the main category
    Then the response status is 400
    And the plant success flag is false
    And the response error for "categoryId" is "Category must be a sub-category"
    And the response message is "Validation failed"
    And no additional plant was saved

  @M3-API-009
  Scenario: Creating a plant rejects a case-insensitive duplicate name
    Given the admin plant categories exist
    And a plant exists for the duplicate name check
    When the admin creates a plant using the same name in upper case
    Then the response status is 409
    And the plant success flag is false
    And the response error for "name" is "Plant name already exists"
    And the response message is "Validation failed"
    And no additional plant was saved

  @M3-API-010
  Scenario: Updating a plant persists its changed name and details
    Given the admin plant categories exist
    And a plant exists for the update check
    When the admin updates that plant with valid details
    Then the response status is 200
    And the plant success flag is true
    And the updated plant details can be retrieved
    And the response message is "Plant updated successfully"

  @M3-API-011
  Scenario: Deleting an unsold plant succeeds and it is no longer found
    Given the admin plant categories exist
    And an unsold plant exists for deletion
    When the admin deletes that plant
    Then the response status is 200
    And the plant success flag is true
    And the response message is "Plant deleted successfully"
    And the deleted plant is not found

  @M3-API-012
  Scenario: Deleting a plant with sales records is rejected
    Given the admin plant categories exist
    And a plant with a sale exists for deletion
    When the admin deletes that plant
    Then the response status is 409
    And the plant success flag is false
    And the response message is "Plant cannot be deleted because it has sales records."
    And the plant still exists

  @M3-API-013
  Scenario: Plant listing rejects a page size above 100
    When the admin requests plants with page size 101
    Then the response status is 400
    And the plant success flag is false
    And the response message is "Size must be between 1 and 100"

  @M3-API-014
  Scenario: Plant search is partial and case-insensitive
    Given the admin plant categories exist
    And a plant exists for the search check
    When the admin searches plants using a lower-case partial name
    Then the response status is 200
    And the plant success flag is true
    And the plant search returns only matching plants
    And the response message is "Plants retrieved successfully"

  @M3-API-015
  Scenario: Filtering by a main category includes its sub-category plants
    Given the admin plant categories exist
    And plants exist in both admin plant sub-categories
    When the admin filters plants by the main category
    Then the response status is 200
    And the plant success flag is true
    And the plant listing contains both sub-category plants

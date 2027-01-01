@api @m2 @regression
Feature: M2 Category Management API (SRS 6.3)

  # Workbook IDs M2-API-001..015; dashboard summary is included under this module.

  @smoke @M2-API-001
  Scenario: A main category is created with a valid name
    When the admin creates a main category with a unique name
    Then the response status is 201
    And the response message is "Category created successfully"
    And the created category has the name that was sent

  @M2-API-003
  Scenario Outline: Names outside 3 to 10 characters are rejected
    When the admin creates a main category named "<name>"
    Then the response status is 400
    And the response error for "name" is "Category name must be between 3 and 10 characters"

    Examples:
      | name        |
      | ab          |
      | abcdefghijk |

  @M2-API-004
  Scenario: A duplicate name is rejected, ignoring upper and lower case
    Given a main category exists
    When the admin creates a main category with the same name in upper case
    Then the response status is 409
    And the response error for "name" is "Category name already exists"

  Scenario: A category name is trimmed before creation
    When the admin creates a unique category name with surrounding whitespace
    Then the response status is 201
    And the trimmed category name is returned

  Scenario: Same category name is allowed under different main categories
    Given two main categories exist
    When the admin creates a sub-category named "Garden" under the second main category
    Then the response status is 201
    And the response data field "name" is "Garden"

  @M2-API-009
  Scenario: A sub-category can be created under a main category
    Given a main category exists
    When the admin creates a sub-category named "Indoor" under it
    Then the response status is 201
    And the response data field "parentId" is the created main category id
    And the response parent name is the created main category name

  @M2-API-002
  Scenario: A category name is required
    When the admin creates a main category named ""
    Then the response status is 400
    And the response error for "name" is "Category name is required"

  @M2-API-015
  Scenario: An unknown category id returns not found
    When the admin requests category id 99999999
    Then the response status is 404
    And the response message is "Category not found"

  @M2-API-006
  Scenario: Updating a category succeeds
    Given a main category exists
    When the admin updates that category to a unique name
    Then the response status is 200
    And the response message is "Category updated successfully"
    And updated category details are returned

  @known @BUG-001
  Scenario: A category cannot be assigned as its own parent
    Given a main category exists
    When the admin tries to assign that category as its own parent
    Then the response status is 400
    And the category remains a main category

  @M2-API-007
  Scenario: Moving a main category with children is rejected
    Given a main category with a sub-category exists
    And another main category exists
    When the admin tries to move the first main category under the second
    Then the response status is 400
    And the response error for "parentId" is "A category with sub-categories cannot be moved under another category"

  @M2-API-008
  Scenario: Deleting a category with one child returns the SRS dependency message
    Given a main category with a sub-category exists
    When the admin deletes that main category
    Then the response status is 409
    And the response message is "Category cannot be deleted because it has 1 sub-category."

  @M2-API-010
  Scenario: An empty category can be deleted
    Given a main category exists
    When the admin deletes that main category
    Then the response status is 200
    And the response message is "Category deleted successfully"

  @M2-API-012
  Scenario: Invalid category list page is rejected
    When the admin requests categories with page zero
    Then the response status is 400
    And the response message is "Page must be 1 or greater"

  @M2-API-013
  Scenario: Categories can be sorted by name descending
    Given two main categories exist
    When the admin requests categories sorted by name descending
    Then the response status is 200
    And the category response is sorted by name descending

  @M2-API-014
  Scenario: Dashboard summary is available to an authenticated admin
    When the admin requests the dashboard summary
    Then the response status is 200
    And the response message is "Dashboard summary retrieved successfully"
    And the dashboard summary has all required metric fields

  @M2-API-011
  Scenario: The sub-category support list is returned by the API
    Given a main category with a sub-category exists
    When the admin requests the sub-category list
    Then the response status is 200
    And the sub-category response contains the created child

  @M2-API-005
  Scenario: Creating a sub-category with a non-existent parent is rejected
    When the admin creates a sub-category with a non-existent parent
    Then the response status is 400
    And the response error for "parentId" is "Parent category not found"

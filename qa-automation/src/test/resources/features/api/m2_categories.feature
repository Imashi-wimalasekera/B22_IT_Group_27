@api @m2 @regression
Feature: M2 Category Management API (SRS 6.3)

  # Workbook IDs M2-API-001..015; dashboard summary is included under this module.

  @smoke
  Scenario: A main category is created with a valid name
    When the admin creates a main category with a unique name
    Then the response status is 201
    And the response message is "Category created successfully"
    And the created category has the name that was sent

  Scenario Outline: Names outside 3 to 10 characters are rejected
    When the admin creates a main category named "<name>"
    Then the response status is 400
    And the response error for "name" is "Category name must be between 3 and 10 characters"

    Examples:
      | name        |
      | ab          |
      | abcdefghijk |

  Scenario: A duplicate name is rejected, ignoring upper and lower case
    Given a main category exists
    When the admin creates a main category with the same name in upper case
    Then the response status is 409
    And the response error for "name" is "Category name already exists"

  Scenario: A category name is trimmed before creation
    When the admin creates a main category named "  Rose  "
    Then the response status is 201
    And the response data field "name" is "Rose"

  Scenario: Same category name is allowed under different main categories
    Given two main categories exist
    When the admin creates a sub-category named "Garden" under the second main category
    Then the response status is 201
    And the response data field "name" is "Garden"

  Scenario: A sub-category can be created under a main category
    Given a main category exists
    When the admin creates a sub-category named "Indoor" under it
    Then the response status is 201
    And the response data field "parentId" is the created main category id

  Scenario: A category name is required
    When the admin creates a main category named ""
    Then the response status is 400
    And the response error for "name" is "Category name is required"

  Scenario: A category cannot be deleted while it has sub-categories
    Given a main category with a sub-category exists
    When the admin deletes that main category
    Then the response status is 400

  Scenario: An unknown category id returns not found
    When the admin requests category id 99999999
    Then the response status is 404

  Scenario: Updating a category succeeds
    Given a main category exists
    When the admin updates that category to a unique name
    Then the response status is 200
    And the response message is "Category updated successfully"

  Scenario: Moving a main category with children is rejected
    Given a main category with a sub-category exists
    And another main category exists
    When the admin tries to move the first main category under the second
    Then the response status is 400
    And the response error for "parentId" is "A category with sub-categories cannot be moved under another category"

  Scenario: Deleting a category with one child returns the SRS dependency message
    Given a main category with a sub-category exists
    When the admin deletes that main category
    Then the response status is 409
    And the response message is "Category cannot be deleted because it has 1 sub-category."

  Scenario: An empty category can be deleted
    Given a main category exists
    When the admin deletes that category
    Then the response status is 200
    And the response message is "Category deleted successfully"

  Scenario: Invalid category list page is rejected
    When the admin requests categories with page zero
    Then the response status is 400

  Scenario: Categories can be sorted by name descending
    Given two main categories exist
    When the admin requests categories sorted by name descending
    Then the response status is 200
    And the category response is sorted by name descending

  Scenario: Dashboard summary is available to an authenticated admin
    When the admin requests the dashboard summary
    Then the response status is 200
    And the dashboard summary has all required metric fields

  Scenario: The sub-category support list is returned by the API
    Given a main category with a sub-category exists
    When the admin requests the sub-category list
    Then the response status is 200
    And the sub-category response contains the created child

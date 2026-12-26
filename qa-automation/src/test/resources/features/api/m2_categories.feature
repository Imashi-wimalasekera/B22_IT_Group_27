@api @m2 @regression
Feature: M2 Category Management API (SRS 6.3)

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

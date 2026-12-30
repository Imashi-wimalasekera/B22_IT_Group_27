@ui @m2 @regression
Feature: M2 Dashboard and Category Management UI (SRS 6.2, 6.3)

  @smoke
  Scenario: Admin login opens dashboard with all summary cards
    Given the admin is logged in
    Then the Dashboard page is shown
    And the dashboard summary cards are visible

  Scenario Outline: Dashboard card links open the matching list
    Given the admin is logged in
    When the admin clicks View <label> on the Dashboard
    Then the admin <page> page is shown
    Examples:
      | label      | page       |
      | categories | Categories |
      | plants     | Plants     |
      | sales      | Sales      |
      | users      | Users      |

  Scenario: Adding a main category shows success and category in list
    Given the admin is logged in
    When the admin opens the Add Category page
    And the admin saves a new main category with a unique name
    Then the category list shows the created category without a parent

  Scenario: Empty category name is rejected
    Given the admin is logged in
    When the admin opens the Add Category page
    And the admin saves the category with the name ""
    Then a validation message "Category name is required" is shown

  Scenario Outline: Category name length outside 3 to 10 is rejected
    Given the admin is logged in
    When the admin opens the Add Category page
    And the admin saves the category with the name "<name>"
    Then a validation message "Category name must be between 3 and 10 characters" is shown
    Examples:
      | name        |
      | ab          |
      | Indoorplant |

  Scenario: Duplicate main category name is rejected case insensitively
    Given the admin is logged in
    And a main category exists
    When the admin opens the Add Category page
    And the admin saves the category with the name "same category name"
    Then a validation message "Category name already exists" is shown

  Scenario: Category list supports partial case insensitive search
    Given the admin is logged in
    And a main category exists
    When the admin opens the Categories page
    And the admin searches categories for the first part of the created name
    Then the category list contains the created category

  Scenario: Category list shows no results for unmatched search
    Given the admin is logged in
    When the admin opens the Categories page
    And the admin searches categories for "NoSuchCategoryXYZ"
    Then the category list shows "No category found"

  Scenario: Cancel category deletion leaves category in the list
    Given the admin is logged in
    And a main category exists
    When the admin cancels deletion of the created category
    Then the category list contains the created category

  Scenario: Edit category updates its name
    Given the admin is logged in
    And a main category exists
    When the admin edits the created category with a new unique name
    Then the category list contains the updated category

  Scenario: Unknown category edit URL shows category not found
    Given the admin is logged in
    When the admin opens category edit URL for id 99999999
    Then the page shows "Category not found"

  @known @BUG-004
  Scenario: Dashboard View users link opens Users page
    Given the admin is logged in
    When the admin clicks View users on the Dashboard
    Then the admin Users page is shown

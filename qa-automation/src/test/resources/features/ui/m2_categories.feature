@ui @m2 @regression
Feature: M2 Dashboard and Category Management UI (SRS 6.2, 6.3)

  @smoke @M2-UI-001
  Scenario: Admin login opens dashboard with all summary cards
    Given the admin is logged in
    Then the Dashboard page is shown
    And the dashboard summary cards are visible

  @M2-UI-002
  Scenario: Dashboard summary counts match category data
    Given the admin is logged in
    When the admin opens the Dashboard page
    Then the dashboard summary counts match the category data

  Scenario Outline: Dashboard card links open the matching list
    Given the admin is logged in
    When the admin clicks View <label> on the Dashboard
    Then the admin <page> page is shown
    Examples:
      | label      | page       |
      | categories | Categories |
      | plants     | Plants     |
      | sales      | Sales      |

  @M2-UI-003
  Scenario: Adding a main category shows success and category in list
    Given the admin is logged in
    When the admin opens the Add Category page
    And the admin saves a new main category with a unique name
    Then the category list shows the created category without a parent

  @M2-UI-004
  Scenario: Empty category name is rejected
    Given the admin is logged in
    When the admin opens the Add Category page
    And the admin saves the category with the name ""
    Then a validation message "Category name is required" is shown

  @M2-UI-005
  Scenario Outline: Category name length outside 3 to 10 is rejected
    Given the admin is logged in
    When the admin opens the Add Category page
    And the admin saves the category with the name "<name>"
    Then a validation message "Category name must be between 3 and 10 characters" is shown
    Examples:
      | name        |
      | ab          |
      | Indoorplant |

  @M2-UI-006
  Scenario: Duplicate main category name is rejected case insensitively
    Given the admin is logged in
    And a main category exists
    When the admin opens the Add Category page
    And the admin saves a category with the same name
    Then a validation message "Category name already exists" is shown

  @M2-UI-007
  Scenario: Admin can create a sub-category under a main category
    Given the admin is logged in
    And a main category exists
    When the admin creates a sub-category with a unique name under that category
    Then the category list shows the sub-category under its parent

  @known @BUG-001 @M2-UI-008
  Scenario: Parent dropdown excludes sub-categories and the current category
    Given the admin is logged in
    And main and sub-categories exist for the parent dropdown
    When the admin checks the parent category dropdown on Add and Edit pages
    Then only eligible main categories are offered as parents

  @M2-UI-009
  Scenario: Edit category updates its name
    Given the admin is logged in
    And a main category exists
    When the admin edits the created category with a new unique name
    Then the category list contains the updated category

  @M2-UI-010
  Scenario: Main category with children cannot be moved under another category
    Given the admin is logged in
    And a main category with a sub-category exists
    And another main category exists
    When the admin tries to move that category in the Edit form
    Then the category move restriction message is shown

  @M2-UI-011
  Scenario: Category linked to plants cannot be deleted
    Given the admin is logged in
    And a sub-category with two plants exists
    When the admin confirms deletion of that category
    Then the category deletion message is "Category cannot be deleted because it has 2 plants."
    And the category remains in the list

  @M2-UI-012
  Scenario: Main category with a sub-category cannot be deleted
    Given the admin is logged in
    And a main category with one sub-category and no plants exists
    When the admin confirms deletion of that category
    Then the category deletion message is "Category cannot be deleted because it has 1 sub-category."
    And the category remains in the list

  @M2-UI-013
  Scenario: Empty category can be deleted
    Given the admin is logged in
    And a main category exists
    When the admin confirms deletion of that category
    Then the page shows the success message "Category deleted successfully"
    And the category is no longer in the list

  @known @BUG-003
  Scenario: Category deletion success message automatically disappears
    Given the admin is logged in
    And a main category exists
    When the admin confirms deletion of that category
    Then the page shows the success message "Category deleted successfully"
    And the category success message disappears automatically

  @known @BUG-003
  Scenario: Category deletion success message clears on a new search
    Given the admin is logged in
    And a main category exists
    When the admin confirms deletion of that category
    Then the page shows the success message "Category deleted successfully"
    When the admin searches categories for "NoSuchCategoryXYZ"
    And the admin submits the category search
    Then no category success message is visible

  @M2-UI-014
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

  @M2-UI-015
  Scenario: Unknown category edit URL shows category not found
    Given the admin is logged in
    When the admin opens category edit URL for id 99999999
    Then the page shows "Category not found"

  @known @BUG-002
  Scenario: Dashboard View users link opens Users page
    Given the admin is logged in
    When the admin clicks View users on the Dashboard
    Then the admin Users page is shown

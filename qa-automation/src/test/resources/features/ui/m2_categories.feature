@ui @m2 @regression
Feature: M2 Category pages and Dashboard (SRS 6.2, 6.3)

  Scenario: Adding a category with an empty name shows a validation message
    Given the admin is logged in
    When the admin opens the Add Category page
    And the admin saves the category with the name ""
    Then a validation message "Category name is required" is shown

  Scenario: Adding a category with a valid name shows the success message
    Given the admin is logged in
    When the admin opens the Add Category page
    And the admin saves a new main category with a unique name
    Then the page shows the success message "Category created successfully"

  # Reported as BUG-004: the link goes to /admin/plants. Fails until it is fixed.
  @known @BUG-004
  Scenario: The View users link on the Dashboard opens the Users page
    Given the admin is logged in
    When the admin clicks View users on the Dashboard
    Then the Users page is shown

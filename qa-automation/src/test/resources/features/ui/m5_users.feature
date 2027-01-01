@ui @m5 @regression
Feature: M5 Registration and User Management UI (SRS 6.6, 7.2)

  @smoke
  Scenario: [M5-UI-001] A guest registers successfully with valid unique details
    Given the guest is on the client registration page
    When the guest registers a new client with a unique username through the UI
    Then registration succeeds and leaves the guest logged out

  Scenario: [M5-UI-002] A guest cannot register with a blank password
    Given the guest is on the client registration page
    When the guest submits registration with username "m5_blank_password" and email "m5_blank_password@example.com", and blank passwords
    Then registration is rejected with validation message "Password is required"
    And the confirmation password is also required
    And the rejected registration has not created an additional account

  Scenario: [M5-UI-003] A guest cannot register with an existing username
    Given the guest is on the client registration page
    When the guest submits registration with username "user", email "m5_duplicate_username@example.com", password "Member5@123", and confirmation "Member5@123"
    Then registration is rejected with validation message "Username is already taken"
    And the rejected registration has not created an additional account

  Scenario: [M5-UI-004] A guest cannot register when passwords do not match
    Given the guest is on the client registration page
    When the guest submits registration with username "m5_password_mismatch", email "m5_password_mismatch@example.com", password "Member5@123", and confirmation "Member5@124"
    Then registration is rejected with validation message "Passwords do not match"
    And the rejected registration has not created an additional account

  Scenario: [M5-UI-005] A guest cannot register with a one-letter email top-level domain
    Given the guest is on the client registration page
    When the guest submits registration with username "m5_invalid_email", email "member5@example.c", password "Member5@123", and confirmation "Member5@123"
    Then registration is rejected with validation message "Please enter a valid email address"
    And the rejected registration has not created an additional account

  Scenario: [M5-UI-006] Username length validation uses the trimmed value
    Given the guest is on the client registration page
    When the guest submits registration with username "  abc  ", email "m5_trimmed_username@example.com", password "Member5@123", and confirmation "Member5@123"
    Then registration is rejected with validation message "Username must be between 4 and 20 characters"
    And the rejected registration has not created an additional account

  Scenario: [M5-UI-007] An admin can search for a client by username
    Given a registered client exists
    And the admin is logged in
    When the admin opens the Users page for that client
    And the admin searches for that client by username
    Then the client row is shown with Active status

  Scenario: [M5-UI-008] The Users page shows client details but not the admin account
    Given the admin is logged in
    When the admin opens the full Users page
    Then the Users table has the expected columns and does not show the admin

  Scenario: [M5-UI-009] An admin can confirm client deactivation
    Given a registered client exists
    And the admin is logged in
    When the admin opens the Users page for that client
    And the admin opens the deactivation dialog
    Then the deactivation dialog asks "Are you sure you want to deactivate"
    When the admin confirms deactivation
    Then the page shows the success message "User deactivated successfully."
    And the client status is "Inactive"

  @known @BUG-002
  Scenario: [M5-UI-010] Cancel in the deactivation dialog keeps the client Active
    Given a registered client exists
    And the admin is logged in
    When the admin opens the Users page for that client
    And the admin presses Deactivate and then Cancel
    Then the client remains "Active" for 3 seconds

  Scenario: [M5-UI-011] An admin can activate an inactive client without confirmation
    Given an inactive registered client exists
    And the admin is logged in
    When the admin opens the Users page for that client
    And the admin activates that client
    Then the activated client has no confirmation dialog
    And the page shows the success message "User activated successfully."
    And the client status is "Active"

  Scenario: [M5-UI-012] The Inactive filter excludes active clients
    Given one active and one inactive registered client exist
    And the admin is logged in
    When the admin opens the full Users page
    And the admin selects Inactive in the status filter
    Then only the inactive client is listed

  Scenario: [M5-UI-013] A client cannot access the admin Users page
    Given the client is logged in
    When the client navigates directly to the admin Users page
    Then the admin login page is shown instead of the Users page

  Scenario: [M5-UI-014] Deactivation logs out a client on their next page reload
    Given a client registered through the registration page is logged in
    When the admin deactivates this client through the API
    And the client reloads the current page
    Then the client is logged out with the inactive-account message

  Scenario: [M5-UI-015] A logged-in client is redirected away from registration
    Given the client is logged in
    When the client navigates directly to the registration page
    Then the client is redirected to the Plant Catalog

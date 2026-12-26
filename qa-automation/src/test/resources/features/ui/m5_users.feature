@ui @m5 @regression
Feature: M5 User Management page (SRS 6.6)

  Scenario: Deactivating a client shows the success message and the Inactive status
    Given a registered client exists
    And the admin is logged in
    When the admin opens the Users page for that client
    And the admin presses Deactivate and then Confirm
    Then the page shows the success message "User deactivated successfully."
    And the client status is "Inactive"

  # Reported as BUG-002: Cancel still deactivates the user. Fails until it is fixed.
  @known @BUG-002
  Scenario: Cancel in the Deactivate dialog keeps the client Active
    Given a registered client exists
    And the admin is logged in
    When the admin opens the Users page for that client
    And the admin presses Deactivate and then Cancel
    Then the client remains "Active" for 3 seconds

@ui @m1 @regression
Feature: M1 Admin login page (SRS 5, 6.1)

  @smoke
  Scenario: Admin logs in and sees the Dashboard
    Given the admin login page is open
    When the user logs in with username "admin" and password "Admin@123"
    Then the Dashboard page is shown

  Scenario: Wrong password shows an error message
    Given the admin login page is open
    When the user logs in with username "admin" and password "wrong-password"
    Then the login page shows the message "Invalid username or password."

  Scenario: Logout shows the success message
    Given the admin is logged in
    When the admin logs out
    Then the login page shows the message "You have been logged out successfully."

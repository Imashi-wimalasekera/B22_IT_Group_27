@api @m5 @regression
Feature: M5 Registration and User Management API (SRS 6.6, 7.2)

  @smoke
  Scenario: [M5-API-001] A guest registers a client without receiving credentials
    When a guest registers a new client with a unique username
    Then the response status is 201
    And the response message is "Registration successful. Please log in."
    And the new account has the role "CLIENT"
    And the registration account status is "ACTIVE"
    And the registration response contains no token or password

  @known @BUG-001
  Scenario: [M5-API-002] Registration ignores ADMIN role and rejects the client from admin login
    When a guest registers a new client and also sends the field role with the value "ADMIN"
    Then the response status is 201
    And the new account has the role "CLIENT"
    When an admin login is attempted with the registered client's credentials
    Then the response status is 403
    And the response message is "You are not authorized to access the Admin App."

  Scenario: Uppercase username cannot bypass the existing username check
    Given a registered client exists
    When a guest registers another client with the same username in upper case
    Then the response status is 409
    And the response error for "username" is "Username is already taken"

  @known @BUG-001
  Scenario: A client created by the registration API can log in through the client API
    Given a registered client exists
    When the registered client logs in through the client API
    Then the response status is 200
    And the response message is "Login successful"

  Scenario: [M5-API-003] Empty registration returns required-field errors for all five fields
    When a guest sends an empty registration object
    Then the response status is 400
    And the response message is "Validation failed"
    And the registration errors contain all five required-field messages

  Scenario: [M5-API-004] Registration rejects a username longer than 20 characters
    When a guest registers with a username longer than 20 characters
    Then the response status is 400
    And the response error for "username" is "Username must be between 4 and 20 characters"
    And the invalid API registration has not created an account

  Scenario: [M5-API-005] Registration rejects a password with no uppercase letter
    When a guest registers with a password that has no uppercase letter
    Then the response status is 400
    And the response error for "password" is "Password must contain at least one uppercase letter, one lowercase letter and one number"
    And the invalid API registration has not created an account

  Scenario: [M5-API-006] Username length validation takes precedence over format validation
    When a guest registers with a short username containing a hyphen
    Then the response status is 400
    And the username validation contains only the length message
    And the invalid API registration has not created an account

  Scenario: [M5-API-007] Registration checks duplicate email without regard to case
    When a guest registers using the admin email in upper case
    Then the response status is 409
    And the response error for "email" is "Email is already registered"
    And the invalid API registration has not created an account

  Scenario: [M5-API-008] Field validation runs before the duplicate username check
    When a guest registers with an existing username and invalid email
    Then the response status is 400
    And the response error for "email" is "Please enter a valid email address"
    And the response has no username validation error
    And the duplicate username still has exactly one account

  Scenario: [M5-API-009] The default user list contains only clients in newest-first UTC order
    When an admin requests the users list without paging or sorting parameters
    Then the response status is 200
    And the response message is "Users retrieved successfully"
    And the default user list contains at most ten client records in newest-first UTC order

  Scenario: [M5-API-010] An admin deactivates an active client
    Given a registered client exists
    When an admin deactivates the registered client through the API
    Then the response status is 200
    And the response message is "User deactivated successfully."
    And the response data status is "INACTIVE"
    And the registered client appears as "INACTIVE" in the user list

  Scenario: [M5-API-011] An admin cannot deactivate a client that is already inactive
    Given an inactive registered client exists
    When the admin deactivates the client again through the API
    Then the response status is 409
    And the response message is "User is already inactive"
    And the registered client appears as "INACTIVE" in the user list

  Scenario: [M5-API-012] An admin cannot activate a client that is already active
    Given a registered client exists
    When the admin activates the already active client through the API
    Then the response status is 409
    And the response message is "User is already active"
    And the registered client appears as "ACTIVE" in the user list

  @ui
  Scenario: [M5-API-013] Deactivation invalidates an existing client token
    Given a client registered through the registration page has an API token
    When the admin deactivates this client through the API
    And the client uses its token issued before deactivation
    Then the old token is rejected with the inactive-account message

  @ui
  Scenario: [M5-API-014] Reactivation does not restore an old token but allows a new login
    Given a client registered through the registration page has an API token
    When the admin deactivates this client through the API
    And the admin reactivates this client through the API
    And the client uses its token issued before deactivation
    Then the old token is rejected as invalid after reactivation
    When the client logs in again and requests its profile
    Then the response status is 200

  Scenario: [M5-API-015] The admin account cannot be deactivated through the client user endpoint
    When an admin attempts to deactivate the admin account
    Then the response status is 404
    And the response message is "User not found"
    When the admin logs in again
    Then the response status is 200

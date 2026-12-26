@api @m5 @regression
Feature: M5 Registration API (SRS 7.2, 4.3)

  @smoke
  Scenario: A guest registers a new client account
    When a guest registers a new client with a unique username
    Then the response status is 201
    And the response message is "Registration successful. Please log in."
    And the new account has the role "CLIENT"

  Scenario: An extra role field cannot create an admin account
    When a guest registers a new client and also sends the field role with the value "ADMIN"
    Then the response status is 201
    And the new account has the role "CLIENT"

  Scenario: The username is unique, ignoring upper and lower case
    Given a registered client exists
    When a guest registers another client with the same username in upper case
    Then the response status is 409
    And the response error for "username" is "Username is already taken"

  # Reported as BUG-001: a client registered through the API cannot log in (404). Fails until fixed.
  @known @BUG-001
  Scenario: A client registered through the API can log in
    Given a registered client exists
    When the registered client logs in through the client API
    Then the response status is 200
    And the response message is "Login successful"

@api @m1 @regression
Feature: M1 Login API (SRS 5, 3.4)

  @smoke
  Scenario: Admin logs in with valid credentials
    When a login request is sent to the admin API with username "admin" and password "Admin@123"
    Then the response status is 200
    And the response message is "Login successful"
    And the response contains a token

  Scenario: Wrong password is rejected
    When a login request is sent to the admin API with username "admin" and password "wrong-password"
    Then the response status is 401
    And the response message is "Invalid username or password."

  Scenario: A client cannot log in to the Admin App
    When a login request is sent to the admin API with username "user" and password "User@123"
    Then the response status is 403
    And the response message is "You are not authorized to access the Admin App."

  Scenario: An admin cannot log in to the Client App
    When a login request is sent to the client API with username "admin" and password "Admin@123"
    Then the response status is 403
    And the response message is "Please use the Admin App to sign in."

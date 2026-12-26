@api @m3 @regression
Feature: M3 Plant Management API (SRS 6.4.2)

  Scenario: A price above 10000.00 is rejected
    When the admin creates a plant with price 10000.01
    Then the response status is 400
    And the response error for "price" is "Price cannot exceed 10000.00"

  # Reported as BUG-011: price 0 is accepted. Fails until it is fixed.
  @known @BUG-011
  Scenario: A price of 0 is rejected
    When the admin creates a plant with price 0
    Then the response status is 400
    And the response error for "price" is "Price must be greater than 0"

@api @m4 @regression
Feature: M4 Sales and purchases API (SRS 6.5.2, 7.5)

  @smoke
  Scenario: An admin sale reduces the plant stock
    Given a plant with price 20 and stock 10 exists
    When the admin sells 2 of the plant
    Then the response status is 201
    And the plant stock is 8

  Scenario: Selling more than the stock is refused
    Given a plant with price 20 and stock 3 exists
    When the admin sells 4 of the plant
    Then the response status is 400
    And the response error for "quantity" is "Only 3 items available in stock"

  Scenario: Selling a plant that has no stock is refused
    Given a plant with price 20 and stock 0 exists
    When the admin sells 1 of the plant
    Then the response status is 409
    And the response message is "This plant is out of stock"

  # Reported as BUG-009: a client purchase does not reduce the stock. Fails until it is fixed.
  @known @BUG-009
  Scenario: A client purchase reduces the plant stock
    Given a plant with price 20 and stock 10 exists
    When the client buys 2 of the plant
    Then the response status is 201
    And the plant stock is 8

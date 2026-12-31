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

  # ---------------------------------------------------------------- added by Member 4 (225106R)

  Scenario: An admin sale is recorded with the total price and customer Admin
    Given a plant with price 20 and stock 10 exists
    When the admin sells 2 of the plant
    Then the response status is 201
    And the response message is "Sale completed successfully"
    And the sale has total price 40.00 and customer "Admin"

  Scenario: A client purchase is saved with the unit price and total price
    Given a plant with price 20 and stock 10 exists
    When the client buys 3 of the plant
    Then the response status is 201
    And the response message is "Purchase completed successfully."
    And the purchase has unit price 20.00 and total price 60.00

  Scenario: A client cannot buy more than the available stock
    Given a plant with price 20 and stock 5 exists
    When the client buys 6 of the plant
    Then the response status is 400
    And the response error for "quantity" is "Only 5 items available in stock"
    And the plant stock is 5

  Scenario: A client cannot buy a plant that has no stock
    Given a plant with price 20 and stock 0 exists
    When the client buys 1 of the plant
    Then the response status is 409
    And the response message is "This plant is out of stock"

  Scenario: A purchase with quantity 0 is refused
    Given a plant with price 20 and stock 5 exists
    When the client buys 0 of the plant
    Then the response status is 400
    And the response error for "quantity" is "Quantity must be greater than 0"

  Scenario: A guest without a token cannot buy a plant
    Given a plant with price 20 and stock 5 exists
    When a guest tries to buy 1 of the plant without a token
    Then the response status is 401
    And the response message is "Authentication required"

  Scenario: Deleting a sale returns the quantity to stock
    Given a plant with price 20 and stock 10 exists
    And the admin has sold 3 of the plant
    When the admin deletes that sale
    Then the response status is 200
    And the response message is "Sale deleted successfully"
    And the plant stock is 10

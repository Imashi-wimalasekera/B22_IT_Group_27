@ui @m4 @regression
Feature: M4 Sales and Buy Plant pages (SRS 6.5, 7.5)

  # ---------------------------------------------------------------- Admin App: Sales and Sell Plant

  Scenario: Sell Plant shows the total and completes the sale
    Given a plant with price 20 and stock 10 exists
    And the admin is logged in
    When the admin opens the Sell Plant page
    And the admin selects the plant and enters the quantity 2
    Then the sale summary shows "Unit price 20.00 × 2 = Total 40.00"
    When the admin presses Sell
    Then the Sales page is shown
    And the page shows the success message "Sale completed successfully"
    And the plant stock is 8

  Scenario: The Sell Plant list shows plants with stock and hides plants with no stock
    Given a plant with price 20 and stock 0 exists
    And a second plant with price 30 and stock 5 exists
    And the admin is logged in
    When the admin opens the Sell Plant page
    Then the Sell Plant list shows the second plant as "(Stock: 5)"
    And the Sell Plant list does not show the plant

  Scenario: Selling more than the stock on the Sell Plant page shows a validation message
    Given a plant with price 20 and stock 3 exists
    And the admin is logged in
    When the admin opens the Sell Plant page
    And the admin selects the plant and enters the quantity 4
    And the admin presses Sell
    Then a validation message "Only 3 items available in stock" is shown
    And the plant stock is 3

  Scenario: An admin sale appears in the Sales list with customer Admin
    Given a plant with price 20 and stock 10 exists
    And the admin has sold 2 of the plant
    And the admin is logged in
    When the admin searches the Sales page for the plant
    Then the Sales list shows the plant with quantity "2", total "40.00" and customer "Admin"

  # ---------------------------------------------------------------- Client App: Buy Plant

  Scenario: The Buy Plant page calculates the total price
    Given a plant with price 20 and stock 10 exists
    And the client is logged in
    When the client opens the Buy Plant page for the plant
    And the client enters the quantity 3
    Then the Buy Plant total price is "60.00"

  Scenario: A successful purchase opens My Purchases with the success message
    Given a plant with price 20 and stock 10 exists
    And the client is logged in
    When the client opens the Buy Plant page for the plant
    And the client enters the quantity 2
    And the client presses Confirm Purchase
    Then the My Purchases page is shown
    And the page shows the success message "Purchase completed successfully."

  Scenario: Buying more than the stock on the Buy Plant page shows a validation message
    Given a plant with price 20 and stock 5 exists
    And the client is logged in
    When the client opens the Buy Plant page for the plant
    And the client enters the quantity 6
    And the client presses Confirm Purchase
    Then a validation message "Only 5 items available in stock" is shown
    And the plant stock is 5

  Scenario: A plant with no stock cannot be bought on the Buy Plant page
    Given a plant with price 20 and stock 0 exists
    And the client is logged in
    When the client opens the Buy Plant page for the plant
    Then the Buy Plant page shows "This plant is out of stock"
    And the Confirm Purchase button is disabled

  # Reported as BUG-009: the stock does not go down after a client purchase. Fails until it is fixed.
  @known @BUG-009
  Scenario: After a purchase the Buy Plant page shows the reduced stock
    Given a plant with price 20 and stock 10 exists
    And the client is logged in
    When the client opens the Buy Plant page for the plant
    And the client enters the quantity 2
    And the client presses Confirm Purchase
    And the client opens the Buy Plant page for the plant
    Then the Buy Plant page shows the available stock "8"

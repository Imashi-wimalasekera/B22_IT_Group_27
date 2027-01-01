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

  # ---------------------------------------------------------------- more Sales page cases (Task 1)

  Scenario: The Sales list shows the required columns, newest sale first
    Given the admin is logged in
    When the admin opens the Sales page
    Then the Sales table has the columns "Plant, Quantity, Total price, Sold date, Customer, Actions"
    And the Sales list is sorted by Sold date, newest first

  Scenario: A client purchase appears in the Sales list with the client's username
    Given a plant with price 20 and stock 10 exists
    And the client has bought 2 of the plant
    And the admin is logged in
    When the admin searches the Sales page for the plant
    Then the Sales list shows the plant with quantity "2", total "40.00" and customer "user"

  Scenario: Searching the Sales page by plant name ignores letter case
    Given a plant with price 20 and stock 10 exists
    And the admin has sold 3 of the plant
    And the client has bought 2 of the plant
    And the admin is logged in
    When the admin searches the Sales page for the plant name in lower case
    Then the Sales list has 2 rows for the plant

  Scenario: Searching the Sales page for "admin" shows only Admin sales
    Given a plant with price 20 and stock 10 exists
    And the admin has sold 1 of the plant
    And the client has bought 1 of the plant
    And the admin is logged in
    When the admin searches the Sales page for "admin"
    Then every row in the Sales list has customer "Admin"

  Scenario: The Client filter shows only client purchases
    Given a plant with price 20 and stock 10 exists
    And the admin has sold 3 of the plant
    And the client has bought 2 of the plant
    And the admin is logged in
    When the admin filters the Sales page by customer type "Client" for the plant
    Then the Sales list has 1 row for the plant
    And the Sales list shows the plant with quantity "2", total "40.00" and customer "user"

  Scenario: The Sales page shows "No sales found" when nothing matches the dates
    Given the admin is logged in
    When the admin filters the Sales page from "2020-01-01" to "2020-01-31"
    Then the Sales page shows the message "No sales found"

  Scenario: Deleting a sale asks for confirmation and returns the quantity to stock
    Given a plant with price 20 and stock 10 exists
    And the admin has sold 3 of the plant
    And the admin is logged in
    When the admin presses Delete on the "Admin" sale of the plant
    Then the delete dialog says "The quantity will be returned to stock."
    When the admin confirms the deletion
    Then the page shows the success message "Sale deleted successfully"
    And the plant stock is 10

  # Reported as BUG-010: the page shows '"Sold to" must be on or after "Sold from"'. Fails until it is fixed.
  @known @BUG-010
  Scenario: The Sales page shows the SRS message when Sold from is after Sold to
    Given the admin is logged in
    When the admin filters the Sales page from "2026-11-30" to "2026-11-01"
    Then the Sold to field shows the message "soldFrom must be on or before soldTo"

  # ---------------------------------------------------------------- more Buy Plant cases (Task 1)

  Scenario: The Buy Plant page shows the plant details with quantity 1 by default
    Given a plant with price 20 and stock 10 exists
    And the client is logged in
    When the client opens the Buy Plant page for the plant
    Then the Buy Plant page shows unit price "20.00", available stock "10", quantity "1" and total "20.00"

  Scenario: A guest is sent to login and brought back to the Buy Plant page
    Given a plant with price 20 and stock 10 exists
    When a guest opens the Buy Plant page for the plant
    Then the client login page is shown with a return to the Buy Plant page
    When the guest logs in with the default client account
    Then the Buy Plant page for the plant is shown

  Scenario: Cancel on the Buy Plant page returns to Plant Details without buying
    Given a plant with price 20 and stock 10 exists
    And the client is logged in
    When the client opens the Buy Plant page for the plant
    And the client enters the quantity 2
    And the client presses Cancel on the Buy Plant page
    Then the Plant Details page for the plant is shown
    And the plant has no sales

  Scenario Outline: The Buy Plant page validates the quantity
    Given a plant with price 20 and stock 5 exists
    And the client is logged in
    When the client opens the Buy Plant page for the plant
    And the client enters the quantity "<quantity>"
    And the client presses Confirm Purchase
    Then a validation message "<message>" is shown
    And the plant has no sales

    Examples:
      | quantity | message                         |
      | 1.5      | Quantity must be a whole number |
      |          | Quantity is required            |

  Scenario: The Buy Plant page shows "Plant not found" for an unknown plant
    Given the client is logged in
    When the client opens the Buy Plant page for a plant that does not exist
    Then the Buy Plant page shows the not found message "Plant not found"

  # Known bug: quantity 0 shows "Quantity must be at least 1" instead of the SRS message.
  # Put the Bug ID from the group's Task 3 report in place of BUG-TBD.
  @known @BUG-TBD
  Scenario: Quantity 0 on the Buy Plant page shows the SRS message
    Given a plant with price 20 and stock 5 exists
    And the client is logged in
    When the client opens the Buy Plant page for the plant
    And the client enters the quantity 0
    And the client presses Confirm Purchase
    Then a validation message "Quantity must be greater than 0" is shown

  # Known bug: quantities 9 and 10 show one unit less (10 x 20.00 shows 180.00). The saved purchase is correct.
  # Put the Bug ID from the group's Task 3 report in place of BUG-TBD.
  @known @BUG-TBD
  Scenario: The Buy Plant total is correct for quantity 10
    Given a plant with price 20 and stock 20 exists
    And the client is logged in
    When the client opens the Buy Plant page for the plant
    And the client enters the quantity 10
    Then the Buy Plant total price is "200.00"

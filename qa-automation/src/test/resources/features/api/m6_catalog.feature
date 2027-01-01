@api @m6 @regression
Feature: M6 Public catalog and Plant Details API (SRS 7.3, 7.4)

  Scenario: A plant with no stock is reported as out of stock
    Given a plant with price 20 and stock 0 exists
    When a guest searches the public catalog for the plant
    Then the response status is 200
    And the first catalog item has the stock status "OUT_OF_STOCK"
    And the first catalog item cannot be bought

  @M6_API_001
  Scenario: Verify plant details for an existing plant ID
    Given a plant with price 500 and stock 10 exists
    When a guest requests the created plant details
    Then the response status is 200
    And the response message is "Plant retrieved successfully"
    And the plant details match the created plant with price 500
    And the plant details have stock status "IN_STOCK"
    And the plant details allow buying true
    And the exact stock quantity is hidden in plant details

  @M6_API_002
  Scenario: Verify plant details when stock is zero
    Given a plant with price 750 and stock 0 exists
    When a guest requests the created plant details
    Then the response status is 200
    And the plant details have stock status "OUT_OF_STOCK"
    And the plant details have stock label "Out of Stock"
    And the plant details allow buying false
    And the exact stock quantity is hidden in plant details

  @M6_API_003
  Scenario: Verify low stock details when one item remains
    Given a plant with price 450 and stock 1 exists
    When a guest requests the created plant details
    Then the response status is 200
    And the plant details have stock status "LOW_STOCK"
    And the plant details have stock label "Only 1 left"
    And the plant details show available quantity 1
    And the plant details allow buying true

  @M6_API_004
  Scenario: Verify low stock details when four items remain
    Given a plant with price 650 and stock 4 exists
    When a guest requests the created plant details
    Then the response status is 200
    And the plant details have stock status "LOW_STOCK"
    And the plant details have stock label "Only 4 left"
    And the plant details show available quantity 4
    And the plant details allow buying true

  @M6_API_005
  Scenario: Verify plant details when five items are available
    Given a plant with price 350 and stock 5 exists
    When a guest requests the created plant details
    Then the response status is 200
    And the plant details have stock status "IN_STOCK"
    And the plant details have stock label "In Stock"
    And the plant details allow buying true
    And the exact stock quantity is hidden in plant details

  @M6_API_006
  Scenario: Verify the error for a nonexistent plant ID
    When a guest requests the public plant with id 999999
    Then the response status is 404
    And the response message is "Plant not found"
    And the plant details request is unsuccessful

  @M6_API_007
  Scenario: Verify accuracy of purchase information
    Given M6 prepares three purchases with different prices and quantities
    When M6 requests purchases with query "page=1&size=100&sortBy=purchaseDate&sortDir=desc"
    Then the response status is 200
    And the response message is "Purchases retrieved successfully"
    And M6 verifies the prepared purchase information

  @M6_API_008 @known @BUG-007
  Scenario: Verify empty purchase history for a new client
    Given M6 prepares a new client with no purchases
    When M6 requests purchases with query ""
    Then the response status is 200
    And the response message is "Purchases retrieved successfully"
    And M6 verifies an empty purchase history

  @M6_API_009
  Scenario: Verify a guest cannot retrieve purchase history
    When M6 requests purchases without authentication
    Then the response status is 401
    And the response message is "Authentication required"
    And M6 verifies purchase access was rejected

  @M6_API_010
  Scenario: Verify an admin cannot retrieve client purchase history
    When M6 requests purchases using an admin token
    Then the response status is 403
    And the response message is "You do not have permission to access this resource"
    And M6 verifies purchase access was rejected

  @M6_API_011 @known @BUG-007
  Scenario: Verify purchase records are isolated between clients
    Given M6 prepares separate purchases for two clients
    When M6 requests purchases with query "page=1&size=100&sortBy=purchaseDate&sortDir=desc"
    Then the response status is 200
    And M6 verifies that the other client's purchase is excluded

  @M6_API_012
  Scenario: Verify validation for page number zero
    Given M6 uses an authenticated client token
    When M6 requests purchases with query "page=0"
    Then the response status is 400
    And the response message is "Page must be 1 or greater"

  @M6_API_013
  Scenario: Verify validation for page size above one hundred
    Given M6 uses an authenticated client token
    When M6 requests purchases with query "size=101"
    Then the response status is 400
    And the response message is "Size must be between 1 and 100"

  @M6_API_014
  Scenario: Verify purchase sorting by quantity in ascending order
    Given M6 prepares three purchases with different prices and quantities
    When M6 requests purchases with query "page=1&size=100&sortBy=quantity&sortDir=asc"
    Then the response status is 200
    And M6 verifies purchases are sorted by "quantity" in "asc" order

  @M6_API_015
  Scenario: Verify purchase sorting by total price in descending order
    Given M6 prepares three purchases with different prices and quantities
    When M6 requests purchases with query "page=1&size=100&sortBy=totalPrice&sortDir=desc"
    Then the response status is 200
    And M6 verifies purchases are sorted by "totalPrice" in "desc" order


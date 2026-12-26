@api @m6 @regression
Feature: M6 Public catalog API (SRS 7.3, 7.4)

  Scenario: A plant with no stock is reported as out of stock
    Given a plant with price 20 and stock 0 exists
    When a guest searches the public catalog for the plant
    Then the response status is 200
    And the first catalog item has the stock status "OUT_OF_STOCK"
    And the first catalog item cannot be bought

  Scenario: An unknown plant id returns not found
    When a guest requests the public plant with id 999999
    Then the response status is 404
    And the response message is "Plant not found"

@ui @m6 @regression
Feature: M6 Plant Catalog page (SRS 7.3)

  # Reported as BUG-008: the card shows "In Stock" and an enabled Buy button. Fails until fixed.
  @known @BUG-008
  Scenario: A plant with no stock shows Out of Stock and a disabled Buy button
    Given a plant with price 20 and stock 0 exists
    When a guest opens the catalog filtered by the plant name
    Then the catalog card shows the stock badge "Out of Stock"
    And the Buy button on the catalog card is disabled

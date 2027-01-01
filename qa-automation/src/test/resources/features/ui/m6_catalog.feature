@ui @m6 @regression
Feature: M6 Plant Details and My Purchases UI (SRS 7.4, 7.6)

  @known @BUG-008
  Scenario: A plant with no stock shows Out of Stock and a disabled Buy button
    Given a plant with price 20 and stock 0 exists
    When a guest opens the catalog filtered by the plant name
    Then the catalog card shows the stock badge "Out of Stock"
    And the Buy button on the catalog card is disabled

  @M6_UI_001
  Scenario: Verify a guest can view the details of an existing plant
    Given a plant with price 500 and stock 10 exists
    When M6 opens the created plant details page
    Then M6 verifies the plant details with price 500
    And M6 verifies the details badge "In Stock" with buying enabled

  @M6_UI_002
  Scenario: Verify a logged-in client can view plant details
    Given a plant with price 500 and stock 10 exists
    And the client is logged in
    When M6 opens the created plant details page
    Then M6 verifies the plant details with price 500
    And M6 verifies Buy opens the selected plant purchase page

  @M6_UI_003
  Scenario: Verify an out-of-stock plant cannot be bought
    Given a plant with price 750 and stock 0 exists
    When M6 opens the created plant details page
    Then M6 verifies the details badge "Out of Stock" with buying disabled

  @M6_UI_004
  Scenario: Verify low stock details at quantity four
    Given a plant with price 650 and stock 4 exists
    When M6 opens the created plant details page
    Then M6 verifies the details badge "Only 4 left" with buying enabled

  @M6_UI_005
  Scenario: Verify In Stock details at quantity five
    Given a plant with price 350 and stock 5 exists
    When M6 opens the created plant details page
    Then M6 verifies the details badge "In Stock" with buying enabled

  @M6_UI_006
  Scenario: Verify the Plant not found page for invalid plant IDs
    When M6 opens invalid plant details URLs
    Then M6 verifies both invalid plant URLs were handled

  @M6_UI_007
  Scenario: Verify Back to Catalog preserves previous catalog state
    Given M6 prepares thirteen matching catalog plants
    When M6 filters the catalog and opens a plant from page two
    Then M6 verifies Back to Catalog restores the previous state

  @M6_UI_008 @known @BUG-007 @BUG-006
  Scenario: Verify a client sees only their own purchase records
    Given M6 prepares UI purchases belonging to different clients
    When M6 opens My Purchases
    Then M6 verifies only the client's own purchases are displayed

  @M6_UI_009
  Scenario: Verify a guest is redirected to login from My Purchases
    When M6 opens My Purchases as a guest
    Then M6 verifies the guest login redirect

  @M6_UI_010 @known @BUG-007
  Scenario: Verify the empty purchase history message
    Given M6 prepares an empty UI client account
    When M6 opens My Purchases
    Then M6 verifies the empty purchase history page

  @M6_UI_011 @known @BUG-006
  Scenario: Verify default purchase order and Sri Lanka time
    Given M6 prepares three recent UI purchases
    When M6 opens My Purchases
    Then M6 verifies the newest purchases and Sri Lanka time

  @M6_UI_012
  Scenario: Verify purchase sorting and persistence
    Given M6 prepares three recent UI purchases
    When M6 opens My Purchases
    Then M6 verifies Plant sorting in both directions and after refresh

  @M6_UI_013 @known @BUG-007
  Scenario: Verify pagination with twelve purchases
    Given M6 prepares twelve purchases for a new client
    When M6 opens My Purchases
    Then M6 verifies purchase pagination

  @M6_UI_014
  Scenario: Verify purchase history is read-only
    Given M6 prepares three recent UI purchases
    When M6 opens My Purchases
    Then M6 verifies purchase history is read-only

  @M6_UI_015
  Scenario: Verify the original purchase price is retained
    Given M6 prepares a purchase and updates the plant price
    When M6 opens My Purchases
    Then M6 verifies the original purchase price remains unchanged

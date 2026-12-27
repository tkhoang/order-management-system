@wip
Feature: Products and stock
  As a manager
  I want to maintain the product catalogue and stock levels
  So that orders only promise what is available

  Scenario: Create a product
    When a manager creates the product "SKU-001" named "Blue mug"
    Then the product "SKU-001" is active

  Scenario: SKUs are unique
    Given a product "SKU-001" exists
    When a manager creates the product "SKU-001" named "Red mug"
    Then the request is rejected as a conflict

  Scenario: Receive stock
    Given a product "SKU-001" exists
    When 10 units of "SKU-001" are received in "WH-PARIS-A-01"
    Then "WH-PARIS-A-01" holds 10 units of "SKU-001"

  Scenario: Transfer stock between locations
    Given "WH-PARIS-A-01" holds 10 units of "SKU-001"
    When 4 units of "SKU-001" are transferred from "WH-PARIS-A-01" to "WH-PARIS-A-02"
    Then "WH-PARIS-A-01" holds 6 units of "SKU-001"
    And "WH-PARIS-A-02" holds 4 units of "SKU-001"
    And the stock movement history records the transfer

  Scenario: Stock can never become negative
    Given "WH-PARIS-A-01" holds 3 units of "SKU-001"
    When 5 units of "SKU-001" are removed from "WH-PARIS-A-01"
    Then the request is rejected as a conflict
    And "WH-PARIS-A-01" still holds 3 units of "SKU-001"

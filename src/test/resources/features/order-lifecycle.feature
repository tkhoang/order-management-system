@wip
Feature: Order lifecycle
  As an operator
  I want to move orders from creation to delivery
  So that every order is shipped and tracked to its recipient

  Background:
    Given "WH-PARIS" holds 10 units of "SKU-001"

  Scenario: Create an order reserves stock
    When an operator creates an order shipping 3 units of "SKU-001" from "WH-PARIS"
    Then the order status is CREATED
    And 3 units of "SKU-001" are reserved in "WH-PARIS"

  Scenario: An order needs at least one line with a positive quantity
    When an operator creates an order with no lines
    Then the request is rejected as invalid

  Scenario: Shipping an order consumes reserved stock
    Given an order shipping 3 units of "SKU-001" from "WH-PARIS" is CREATED
    When the operator ships the order
    Then the order status is SHIPPED
    And "WH-PARIS" holds 7 units of "SKU-001"

  Scenario: Delivering a shipped order
    Given an order shipping 3 units of "SKU-001" from "WH-PARIS" is SHIPPED
    When the operator marks the order as delivered
    Then the order status is DELIVERED
    And the delivery date is recorded

  Scenario: Cancelling a created order releases the reservation
    Given an order shipping 3 units of "SKU-001" from "WH-PARIS" is CREATED
    When the operator cancels the order
    Then the order status is CANCELLED
    And no units of "SKU-001" are reserved in "WH-PARIS"

  Scenario Outline: Invalid transitions are refused
    Given an order shipping 3 units of "SKU-001" from "WH-PARIS" is <status>
    When the operator tries to <action> the order
    Then the request is rejected as a conflict

    Examples:
      | status    | action  |
      | CREATED   | deliver |
      | SHIPPED   | cancel  |
      | DELIVERED | ship    |
      | CANCELLED | ship    |

  Scenario: Only created orders can be edited
    Given an order shipping 3 units of "SKU-001" from "WH-PARIS" is SHIPPED
    When the operator changes the quantity to 2
    Then the request is rejected as a conflict

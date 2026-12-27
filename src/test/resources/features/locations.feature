@wip
Feature: Storage locations
  As a manager
  I want to describe where stock is stored
  So that stock and shipments can be tracked per location

  Scenario: Create a warehouse with zones and bins
    When a manager creates the warehouse "WH-PARIS"
    And creates the zone "WH-PARIS-A" inside "WH-PARIS"
    And creates the bin "WH-PARIS-A-01" inside "WH-PARIS-A"
    Then "WH-PARIS-A-01" belongs to "WH-PARIS"

  Scenario: Location codes are unique
    Given a location "WH-PARIS" exists
    When a manager creates the warehouse "WH-PARIS"
    Then the request is rejected as a conflict

  Scenario: A location holding stock cannot be deleted
    Given the bin "WH-PARIS-A-01" holds 5 units of "SKU-001"
    When a manager deletes "WH-PARIS-A-01"
    Then the request is rejected as a conflict
    But the manager can deactivate "WH-PARIS-A-01"

@wip
Feature: Access control
  As an administrator
  I want each user to act only within their role and locations
  So that stock and orders are protected from unauthorised changes

  Background:
    Given the following users exist:
      | username | role     | locations  |
      | alice    | ADMIN    | all        |
      | marc     | MANAGER  | all        |
      | olga     | OPERATOR | WH-PARIS   |
      | victor   | VIEWER   | all        |

  Scenario: A user authenticates with valid credentials
    When "olga" logs in with a valid password
    Then the user receives an access token

  Scenario: A user is rejected with invalid credentials
    When "olga" logs in with a wrong password
    Then the login is refused

  Scenario Outline: Permissions depend on the role
    When "<user>" tries to <action>
    Then the request is <outcome>

    Examples:
      | user   | action              | outcome    |
      | alice  | create a user       | accepted   |
      | marc   | create a user       | forbidden  |
      | marc   | create a location   | accepted   |
      | olga   | create a product    | forbidden  |
      | olga   | create an order     | accepted   |
      | victor | create an order     | forbidden  |
      | victor | list orders         | accepted   |

  Scenario: An operator cannot act outside their locations
    Given a location "WH-LYON" exists
    When "olga" tries to ship an order from "WH-LYON"
    Then the request is forbidden

  Scenario: Every write action is audited
    When "marc" creates a location "WH-NANTES"
    Then the audit log records that "marc" created location "WH-NANTES"

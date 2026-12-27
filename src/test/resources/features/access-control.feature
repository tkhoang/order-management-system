Feature: Access control
  As an administrator
  I want each user to act only within their role and locations
  So that stock and orders are protected from unauthorised changes

  Background:
    Given the following users exist:
      | username | role     |
      | alice    | ADMIN    |
      | marc     | MANAGER  |
      | olga     | OPERATOR |
      | victor   | VIEWER   |

  Scenario Outline: An authenticated user is recognised with their role
    Given "<user>" has a valid access token
    When "<user>" asks who they are
    Then the API answers with username "<user>" and role <role>

    Examples:
      | user   | role     |
      | alice  | ADMIN    |
      | marc   | MANAGER  |
      | olga   | OPERATOR |
      | victor | VIEWER   |

  Scenario: A request without an access token is refused
    When someone asks who they are without an access token
    Then the request is refused as unauthenticated

  Scenario Outline: An access token that cannot be trusted is refused
    When someone asks who they are with an access token that <defect>
    Then the request is refused as unauthenticated

    Examples:
      | defect                             |
      | has expired                        |
      | has been tampered with             |
      | was issued by another provider     |
      | was issued for another application |

  Scenario: A user can have several roles
    Given a user "nina" has the roles OPERATOR and VIEWER
    When "nina" asks who they are
    Then the API answers with username "nina" and roles OPERATOR and VIEWER

  Scenario: A user without a role is refused
    Given a user "nina" has no role
    When "nina" asks who they are
    Then the request is forbidden

  @wip
  Scenario Outline: Only an administrator can create a user account
    When "<user>" tries to create a user account
    Then the request is <outcome>

    Examples:
      | user   | outcome   |
      | alice  | accepted  |
      | marc   | forbidden |
      | olga   | forbidden |
      | victor | forbidden |

  @wip
  Scenario: Visitors cannot create their own account
    When a visitor looks for a way to sign up
    Then self-registration is not available

  @wip
  Scenario Outline: Permissions depend on the role
    When "<user>" tries to <action>
    Then the request is <outcome>

    Examples:
      | user   | action              | outcome    |
      | marc   | create a location   | accepted   |
      | olga   | create a product    | forbidden  |
      | olga   | create an order     | accepted   |
      | victor | create an order     | forbidden  |
      | victor | list orders         | accepted   |

  @wip
  Scenario: An operator cannot act outside their locations
    Given a location "WH-LYON" exists
    And "olga" is restricted to "WH-PARIS"
    When "olga" tries to ship an order from "WH-LYON"
    Then the request is forbidden

  @wip
  Scenario: Every write action is audited
    When "marc" creates a location "WH-NANTES"
    Then the audit log records that "marc" created location "WH-NANTES"

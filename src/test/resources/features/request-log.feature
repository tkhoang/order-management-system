Feature: Request log
  As the person running the service
  I want a trace of every request
  So that I can understand problems and notice suspicious activity

  @wip
  Scenario: A request is logged with its author and result
    When "olga" sends a request to view their identity
    Then the request log has one line with the method GET, the path "/me" and the status 200
    And that line names the user "olga"
    And that line has a duration and a trace ID

  @wip
  Scenario: A request refused by the access rules is logged
    When "victor" sends a request to create an organization
    Then the request log has one line with the method POST, the path "/organizations" and the status 403
    And that line names the user "victor"

  @wip
  Scenario: A request without an access token is logged as anonymous
    When someone sends a request to view their identity without an access token
    Then the request log has one line with the method GET, the path "/me" and the status 401
    And that line names no user

  @wip
  Scenario: The caller receives the trace ID
    When "olga" sends a request to view their identity
    Then the response contains the trace ID of the logged line

  @wip
  Scenario Outline: Secrets and request contents are never logged
    When "alice" sends a request containing <content>
    Then that content does not appear in the logs

    Examples:
      | content           |
      | an access token   |
      | a request body    |
      | a query parameter |

  @wip
  Scenario: A caller cannot forge a log line
    When someone sends a request whose path contains a line break
    Then the logs contain no line written by the caller

  @wip
  Scenario: An unexpected error is explained in the logs only
    Given the service fails unexpectedly while handling a request
    When "alice" sends that request
    Then the logs contain the details of the error with its trace ID
    And the caller only receives a general error message and the trace ID

  @wip
  Scenario: Health checks are not logged
    When the service health is checked
    Then the request log has no line for that check

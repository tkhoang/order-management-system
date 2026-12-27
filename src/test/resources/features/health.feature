Feature: Service health
  As an operator
  I want to know whether the service is running
  So that I can detect outages quickly

  Scenario: The service is up
    When an operator checks the service health
    Then the service reports that it is up

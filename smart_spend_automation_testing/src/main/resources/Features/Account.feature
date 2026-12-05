Feature: Account Management

  Background:
    Given user is logged in and opens Account page

  Scenario: Account page loads successfully
    Then Account page should be loaded

  Scenario: Update full name
    When user updates full name
    Then updated full name should be saved

  Scenario: Update email
    When user updates email
    Then updated email should be saved

  Scenario: Update password
    When user updates password
    Then password should be updated

  Scenario: Update monthly budget
    When user updates monthly budget
    Then updated monthly budget should be saved
Feature: Add Expense Management

  Background:
    Given user is logged in and opens Add Expense form

  Scenario: Add Expense form loads successfully
    Then Add Expense form should be displayed

  Scenario: Add valid expense
    When user enters valid expense details and submits
    Then the new expense should be added to the expense list

  Scenario: Add expense with empty amount
    When user submits expense with empty amount
    Then Add Expense form should remain open

  Scenario: Add expense with invalid amount
    When user submits expense with negative amount
    Then Add Expense form should remain open

  Scenario: Add expense without selecting category defaults to Other
    When user submits expense without category
    Then the new expense should be added to the expense list
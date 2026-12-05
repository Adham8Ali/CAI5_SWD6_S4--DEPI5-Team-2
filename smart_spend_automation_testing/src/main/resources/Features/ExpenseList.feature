Feature: Expense List Management

  Background:
    Given user is logged in on dashboard

  Scenario: Expense List page loads successfully
    When user opens Expense List page
    Then Expense List page should be loaded

  Scenario: Search expenses by amount
    Given a test expense exists in the list
    When user searches for the test expense amount
    Then matching expense rows should be displayed

  Scenario: Search expenses with non-matching value
    When user opens Expense List page
    And user searches for a non-existent expense
    Then no matching expense rows should be displayed

  Scenario: Sort expenses by amount
    When user opens Expense List page
    And user sorts expenses by amount
    Then expenses should be ordered by amount

  Scenario: Edit an existing expense
    Given a test expense exists in the list
    When user edits the test expense amount
    Then the updated expense amount should be displayed

  Scenario: Delete an expense
    Given a test expense exists in the list
    When user deletes the test expense
    Then the test expense should be removed from the list
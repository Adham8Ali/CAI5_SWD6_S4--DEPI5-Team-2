Feature: Home Dashboard Management

  Background:
    Given user is logged in and on the Home dashboard

  Scenario: Dashboard loads with summary cards and spending chart
    Then dashboard summary cards and spending chart should be displayed

  Scenario: Category breakdown section is displayed
    Then category breakdown section should be displayed

  Scenario: View all recent transactions navigates to Expense List
    When user clicks View All on recent transactions
    Then user should be navigated to Expense List page

  Scenario: View all categories keeps user on dashboard
    When user clicks View All on categories
    Then category breakdown details should be visible on dashboard

  Scenario: Delete recent transaction from dashboard
    Given a temporary expense exists on the dashboard
    When user deletes the temporary expense from recent transactions
    Then the temporary expense should be removed from recent transactions

  Scenario: Logout from dashboard
    When user clicks logout from dashboard
    Then user should be logged out to sign in page
package tests;

import baseTest.BaseTests;

import java.math.BigDecimal;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import pages.AddExpensePage;
import pages.ExpenseListPage;

public class ExpenseListTests extends BaseTests {

    private ExpenseListPage openList() {
        ExpenseListPage page = new ExpenseListPage(driver);
        page.open();

        return page;
    }

    @Test(groups = {"Smoke", "Regression"})
    public void testExpenseListLoadsSuccessfully() {
        Assert.assertTrue(openList().isLoaded());
    }

    @Test(groups = "Regression")
    public void testSearchExistingExpense() {
        ExpenseListPage page = openList();

        page.waitUntilLoaded();
        page.searchFor("Food");

        wait.until(d -> page.matchingRows("Food") > 0);

        Assert.assertTrue(page.matchingRows("Food") > 0);
    }

    @Test(groups = "Regression")
    public void testSearchNonExistingExpense() {
        ExpenseListPage page = openList();

        page.waitUntilLoaded();
        page.searchFor("qa-no-match-" + TestData.marker());

        Assert.assertTrue(page.searchValue().startsWith("qa-no-match-"));
        Assert.assertEquals(page.matchingRows("qa-no-match-"), 0);
    }

    @Test(groups = "Regression")
    public void testSortExpensesByAmount() {
        ExpenseListPage page = openList();

        page.waitUntilLoaded();
        page.sortByAmount();

        Assert.assertEquals(page.selectedSort(), "Sort by Amount");

        List<BigDecimal> amounts = page.amountValues();

        Assert.assertTrue(
                amounts.size() > 1,
                "The live account needs at least two rows to check sorting."
        );

        for (int i = 1; i < amounts.size(); i++) {
            Assert.assertTrue(
                    amounts.get(i - 1).compareTo(amounts.get(i)) >= 0,
                    "Amounts should be ordered from highest to lowest."
            );
        }
    }

    @Test(groups = "Regression")
    public void testEditExpense() {
        String amount = TestData.uniqueAmount();
        String updatedAmount = TestData.uniqueAmount();

        while (updatedAmount.equals(amount)) {
            updatedAmount = TestData.uniqueAmount();
        }

        ExpenseListPage page = new ExpenseListPage(driver);

        boolean created = false;

        try {
            addOwnExpense(amount);
            created = true;

            page.open();
            page.waitUntilLoaded();

            wait.until(d -> page.containsAmount(amount));

            page.editAmount(amount, updatedAmount);

            Assert.assertTrue(page.containsAmount(updatedAmount));

        } finally {
            if (created) {
                String cleanupAmount = page.containsAmount(updatedAmount)
                        ? updatedAmount
                        : amount;

                if (page.containsAmount(cleanupAmount)) {
                    page.deleteAmount(cleanupAmount);
                } else {
                    cleanupExpenseOnDashboard(cleanupAmount);
                }
            }
        }
    }

    @Test(groups = "Regression")
    public void testDeleteExpense() {
        String amount = TestData.uniqueAmount();

        ExpenseListPage page = new ExpenseListPage(driver);

        boolean created = false;

        try {
            addOwnExpense(amount);
            created = true;

            page.open();
            page.waitUntilLoaded();

            wait.until(d -> page.containsAmount(amount));

            page.deleteAmount(amount);

            Assert.assertFalse(page.containsAmount(amount));

        } finally {
            if (created && page.containsAmount(amount)) {
                cleanupExpenseOnDashboard(amount);
            }
        }
    }

    private void addOwnExpense(String amount) {
        AddExpensePage addExpense = new AddExpensePage(driver);

        addExpense.open();
        addExpense.addExpense(amount, "Food");

        wait.until(d -> !addExpense.isFormOpen());

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
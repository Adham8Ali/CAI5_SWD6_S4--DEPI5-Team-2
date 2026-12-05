package tests;

import baseTest.BaseTests;

import java.time.Duration;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import pages.AddExpensePage;
import pages.ExpenseListPage;
import pages.HomePage;

public class AddExpenseTests extends BaseTests {

    @Test(groups = {"Smoke", "Regression"})
    public void testAddExpenseWithValidData() {
        String amount = TestData.uniqueAmount();

        AddExpensePage addExpense = new AddExpensePage(driver);
        HomePage home = new HomePage(driver);

        boolean submitted = false;

        addExpense.open();

        try {
            addExpense.addExpense(amount, "Food");
            submitted = true;

            wait.until(d -> !addExpense.isFormOpen());

            boolean foundOnDashboard = isExpenseVisibleOnDashboard(home, amount);

            if (!foundOnDashboard) {
                home.viewAllRecentTransactions();

                ExpenseListPage expenseList = new ExpenseListPage(driver);
                expenseList.waitUntilLoaded();

                wait.until(d -> expenseList.containsAmount(amount));

                Assert.assertTrue(expenseList.containsAmount(amount));

            } else {
                Assert.assertTrue(home.containsExpenseAmount(amount));
            }

        } finally {
            if (submitted) {
                cleanupExpenseOnDashboard(amount);
            }
        }
    }

    @Test(groups = "Regression")
    public void testAddExpenseWithEmptyAmount() {
        AddExpensePage page = new AddExpensePage(driver);

        page.open();
        page.selectCategory("Food");
        page.submit();

        Assert.assertEquals(
                page.acceptAlertIfPresent(),
                "Enter valid amount"
        );

        Assert.assertTrue(page.isFormOpen());
    }

    @Test(groups = "Regression")
    public void testAddExpenseWithInvalidAmount() {
        AddExpensePage page = new AddExpensePage(driver);

        page.open();
        page.enterAmount("not-a-number");
        page.submit();

        Assert.assertEquals(
                page.acceptAlertIfPresent(),
                "Enter valid amount"
        );

        Assert.assertTrue(page.isFormOpen());
        Assert.assertTrue(page.currentAmount().isEmpty());
    }

    @Test(groups = "Regression")
    public void testAddExpenseWithoutCategory() {
        String amount = TestData.uniqueAmount();

        String formattedAmount = String.format(
                Locale.US,
                "%,.2f",
                Double.parseDouble(amount)
        );

        AddExpensePage page = new AddExpensePage(driver);
        HomePage home = new HomePage(driver);

        boolean created = false;

        page.open();

        try {
            page.enterAmount(amount);
            page.selectNoCategory();
            page.submit();
            page.acceptAlertIfPresent();

            created = true;

            wait.until(d -> !page.isFormOpen());

            if (isExpenseVisibleOnDashboard(home, amount)) {

                String rowText = driver.findElement(
                        By.xpath("//table//tr[contains(normalize-space(.),'" + formattedAmount + "')]")
                ).getText();

                Assert.assertTrue(
                        rowText.toLowerCase().contains("other"),
                        "Expected default category 'Other' but found: " + rowText
                );

            } else {

                home.viewAllRecentTransactions();

                ExpenseListPage expenseList = new ExpenseListPage(driver);
                expenseList.waitUntilLoaded();

                wait.until(d -> expenseList.containsAmount(amount));

                boolean hasOtherCategory = !driver.findElements(
                        By.xpath(
                                "//*[contains(normalize-space(.),'" + formattedAmount
                                        + "') and contains(translate(normalize-space(.),'OTHER','other'),'other')]"
                        )
                ).isEmpty();

                Assert.assertTrue(
                        hasOtherCategory,
                        "Expected default category 'Other' for amount: " + formattedAmount
                );
            }

        } finally {
            if (created) {
                cleanupExpenseOnDashboard(amount);
            }
        }
    }

    @Test(groups = {"Smoke", "Regression"})
    public void testAddedExpenseAppearsInExpenseList() {
        String amount = TestData.uniqueAmount();

        AddExpensePage addExpense = new AddExpensePage(driver);
        HomePage home = new HomePage(driver);

        boolean created = false;

        try {
            addExpense.open();
            addExpense.addExpense(amount, "Food");

            created = true;

            wait.until(d -> !addExpense.isFormOpen());

            home.viewAllRecentTransactions();

            ExpenseListPage expenseList = new ExpenseListPage(driver);
            expenseList.waitUntilLoaded();

            wait.until(d -> expenseList.containsAmount(amount));

            Assert.assertTrue(expenseList.containsAmount(amount));

        } finally {
            if (created) {
                cleanupExpenseOnDashboard(amount);
            }
        }
    }

    private boolean isExpenseVisibleOnDashboard(HomePage home, String amount) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(d -> home.containsExpenseAmount(amount));

            return true;

        } catch (TimeoutException e) {
            return false;
        }
    }
}
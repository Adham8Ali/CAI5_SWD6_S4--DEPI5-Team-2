package StepDefinitions;

import Hooks.Hook;
import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import pages.AddExpensePage;
import pages.ExpenseListPage;
import pages.LoginPage;

public class ExpenseListDef {

    WebDriver driver;
    WebDriverWait wait;
    ExpenseListPage expenseListPage;

    String testAmount;
    String updatedAmount;
    String category = "Food";
    boolean cleanupNeeded = false;

    @Given("user is logged in on dashboard")
    public void userIsLoggedInOnDashboard() {
        driver = Hook.getDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        String email = Hook.dotenv.get("SMART_SPEND_TEST_EMAIL");
        String password = Hook.dotenv.get("SMART_SPEND_TEST_PASSWORD");

        new LoginPage(driver).login(email, password);
        wait.until(d -> d.getCurrentUrl().contains("/dashboard"));

        expenseListPage = new ExpenseListPage(driver);
    }

    @When("user opens Expense List page")
    public void userOpensExpenseListPage() {
        expenseListPage.open();
        expenseListPage.waitUntilLoaded();
    }

    @Then("Expense List page should be loaded")
    public void expenseListPageShouldBeLoaded() {
        Assert.assertTrue(expenseListPage.isLoaded());
    }

    @Given("a test expense exists in the list")
    public void aTestExpenseExistsInTheList() {
        testAmount = "64." + ((System.currentTimeMillis() % 88) + 11);
        cleanupNeeded = true;

        AddExpensePage addExpensePage = new AddExpensePage(driver);
        addExpensePage.open();
        addExpensePage.addExpense(testAmount, category);
        addExpensePage.acceptAlertIfPresent();

        expenseListPage.open();
        expenseListPage.waitUntilLoaded();
        Assert.assertTrue(expenseListPage.containsAmount(testAmount));
    }

    @When("user searches for the test expense amount")
    public void userSearchesForTheTestExpenseAmount() {
        expenseListPage.searchFor(testAmount);
    }

    @Then("matching expense rows should be displayed")
    public void matchingExpenseRowsShouldBeDisplayed() {
        Assert.assertEquals(expenseListPage.searchValue(), testAmount);
        Assert.assertTrue(expenseListPage.containsAmount(testAmount));
        Assert.assertTrue(expenseListPage.matchingRows(testAmount) >= 1);
    }

    @And("user searches for a non-existent expense")
    public void userSearchesForANonExistentExpense() {
        expenseListPage.searchFor("NO_MATCH_999999");
    }

    @Then("no matching expense rows should be displayed")
    public void noMatchingExpenseRowsShouldBeDisplayed() {
        Assert.assertEquals(expenseListPage.matchingRows("NO_MATCH_999999"), 0);
    }

    @And("user sorts expenses by amount")
    public void userSortsExpensesByAmount() {
        expenseListPage.sortByAmount();
    }

    @Then("expenses should be ordered by amount")
    public void expensesShouldBeOrderedByAmount() {
        Assert.assertEquals(expenseListPage.selectedSort(), "Sort by Amount");
        List<BigDecimal> values = expenseListPage.amountValues();
        Assert.assertTrue(
                isSortedAscending(values) || isSortedDescending(values),
                "Expenses are not sorted by amount: " + values
        );
    }

    @When("user edits the test expense amount")
    public void userEditsTheTestExpenseAmount() {
        updatedAmount = new BigDecimal(testAmount)
                .add(BigDecimal.TEN)
                .setScale(2)
                .toPlainString();

        expenseListPage.editAmount(testAmount, updatedAmount);
    }

    @Then("the updated expense amount should be displayed")
    public void theUpdatedExpenseAmountShouldBeDisplayed() {
        Assert.assertTrue(expenseListPage.containsAmount(updatedAmount));
        Assert.assertFalse(expenseListPage.containsAmount(testAmount));
    }

    @When("user deletes the test expense")
    public void userDeletesTheTestExpense() {
        expenseListPage.deleteAmount(testAmount);
        cleanupNeeded = false;
    }

    @Then("the test expense should be removed from the list")
    public void theTestExpenseShouldBeRemovedFromTheList() {
        Assert.assertFalse(expenseListPage.containsAmount(testAmount));
    }

    @After(order = 20000)
    public void cleanupTestExpense() {
        if (!cleanupNeeded || driver == null || expenseListPage == null) {
            return;
        }

        try {
            if (!driver.getCurrentUrl().contains("expense")) {
                expenseListPage.open();
                expenseListPage.waitUntilLoaded();
            }
            if (updatedAmount != null && expenseListPage.containsAmount(updatedAmount)) {
                expenseListPage.deleteAmount(updatedAmount);
            }
            if (testAmount != null && expenseListPage.containsAmount(testAmount)) {
                expenseListPage.deleteAmount(testAmount);
            }
        } catch (Exception ignored) {
        }
    }

    private boolean isSortedAscending(List<BigDecimal> values) {
        for (int i = 0; i < values.size() - 1; i++) {
            if (values.get(i).compareTo(values.get(i + 1)) > 0) {
                return false;
            }
        }
        return true;
    }

    private boolean isSortedDescending(List<BigDecimal> values) {
        for (int i = 0; i < values.size() - 1; i++) {
            if (values.get(i).compareTo(values.get(i + 1)) < 0) {
                return false;
            }
        }
        return true;
    }
}
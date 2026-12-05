package StepDefinitions;

import Hooks.Hook;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.Duration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import pages.AddExpensePage;
import pages.ExpenseListPage;
import pages.HomePage;
import pages.LoginPage;

public class HomeDef {

    WebDriver driver;
    WebDriverWait wait;
    HomePage homePage;

    String testAmount;
    String category = "Food";
    boolean cleanupNeeded = false;

    @Given("user is logged in and on the Home dashboard")
    public void userIsLoggedInAndOnTheHomeDashboard() {
        driver = Hook.getDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        String email = Hook.dotenv.get("SMART_SPEND_TEST_EMAIL");
        String password = Hook.dotenv.get("SMART_SPEND_TEST_PASSWORD");

        new LoginPage(driver).login(email, password);
        wait.until(d -> d.getCurrentUrl().contains("/dashboard"));

        homePage = new HomePage(driver);
        wait.until(d -> homePage.isDashboardDisplayed());
    }

    @Then("dashboard summary cards and spending chart should be displayed")
    public void dashboardSummaryCardsAndSpendingChartShouldBeDisplayed() {
        Assert.assertTrue(homePage.isDashboardDisplayed());
        Assert.assertTrue(homePage.areSummaryCardsDisplayed());
        Assert.assertTrue(homePage.isSpendingChartDisplayed());
    }

    @Then("category breakdown section should be displayed")
    public void categoryBreakdownSectionShouldBeDisplayed() {
        String breakdown = homePage.categoryBreakdownText();
        Assert.assertNotNull(breakdown);
        Assert.assertFalse(breakdown.isBlank());
    }

    @When("user clicks View All on recent transactions")
    public void userClicksViewAllOnRecentTransactions() {
        homePage.viewAllRecentTransactions();
    }

    @Then("user should be navigated to Expense List page")
    public void userShouldBeNavigatedToExpenseListPage() {
        wait.until(d -> d.getCurrentUrl().contains("expense-list"));
        Assert.assertTrue(driver.getCurrentUrl().contains("expense-list"));
    }

    @When("user clicks View All on categories")
    public void userClicksViewAllOnCategories() {
        homePage.viewAllCategories();
    }

    @Then("category breakdown details should be visible on dashboard")
    public void categoryBreakdownDetailsShouldBeVisibleOnDashboard() {
        Assert.assertTrue(homePage.pagePath().contains("/dashboard"));
        Assert.assertFalse(homePage.categoryBreakdownText().isBlank());
    }

    @Given("a temporary expense exists on the dashboard")
    public void aTemporaryExpenseExistsOnTheDashboard() {
        testAmount = "53." + ((System.currentTimeMillis() % 88) + 11);
        cleanupNeeded = true;

        AddExpensePage addExpensePage = new AddExpensePage(driver);
        addExpensePage.open();
        addExpensePage.addExpense(testAmount, category);
        addExpensePage.acceptAlertIfPresent();

        wait.until(d -> homePage.containsExpenseAmount(testAmount));
        Assert.assertTrue(homePage.containsExpenseAmount(testAmount));
    }

    @When("user deletes the temporary expense from recent transactions")
    public void userDeletesTheTemporaryExpenseFromRecentTransactions() {
        homePage.deleteExpenseByAmount(testAmount);
        cleanupNeeded = false;
    }

    @Then("the temporary expense should be removed from recent transactions")
    public void theTemporaryExpenseShouldBeRemovedFromRecentTransactions() {
        Assert.assertFalse(homePage.containsExpenseAmount(testAmount));
    }

    @When("user clicks logout from dashboard")
    public void userClicksLogoutFromDashboard() {
        homePage.logout();
    }

    @Then("user should be logged out to sign in page")
    public void userShouldBeLoggedOutToSignInPage() {
        wait.until(d -> homePage.hasSignInNavigation() || d.getCurrentUrl().contains("login"));
        Assert.assertTrue(
                homePage.hasSignInNavigation() || driver.getCurrentUrl().contains("login"),
                "User was not redirected to login/landing navigation after logout"
        );
    }

    @After(order = 20000)
    public void cleanupDashboardTestExpense() {
        if (!cleanupNeeded || driver == null || testAmount == null) {
            return;
        }

        try {
            if (homePage != null && homePage.containsExpenseAmount(testAmount)) {
                homePage.deleteExpenseByAmount(testAmount);
                return;
            }
            ExpenseListPage expenseListPage = new ExpenseListPage(driver);
            expenseListPage.open();
            expenseListPage.waitUntilLoaded();
            if (expenseListPage.containsAmount(testAmount)) {
                expenseListPage.deleteAmount(testAmount);
            }
        } catch (Exception ignored) {
        }
    }
}
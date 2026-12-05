package StepDefinitions;

import Hooks.Hook;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.Duration;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import pages.AddExpensePage;
import pages.ExpenseListPage;
import pages.HomePage;
import pages.LoginPage;

public class AddExpenseDef {

    AddExpensePage addExpensePage;
    String testAmount = "77." + ((System.currentTimeMillis() % 88) + 11);
    String category = "Food";

    @Given("user is logged in and opens Add Expense form")
    public void userIsLoggedInAndOpensAddExpenseForm() {
        String email = Hook.dotenv.get("SMART_SPEND_TEST_EMAIL");
        String password = Hook.dotenv.get("SMART_SPEND_TEST_PASSWORD");

        new LoginPage(Hook.getDriver()).login(email, password);
        new WebDriverWait(Hook.getDriver(), Duration.ofSeconds(10))
                .until(d -> d.getCurrentUrl().contains("/dashboard"));

        addExpensePage = new AddExpensePage(Hook.getDriver());
        addExpensePage.open();
    }

    @Then("Add Expense form should be displayed")
    public void addExpenseFormShouldBeDisplayed() {
        Assert.assertTrue(addExpensePage.isFormDisplayed());
    }

    @When("user enters valid expense details and submits")
    public void userEntersValidExpenseDetailsAndSubmits() {
        addExpensePage.addExpense(testAmount, category);
        addExpensePage.acceptAlertIfPresent();
    }

    @Then("the new expense should be added to the expense list")
    public void theNewExpenseShouldBeAddedToTheExpenseList() {
        HomePage home = new HomePage(Hook.getDriver());
        home.viewAllRecentTransactions();

        ExpenseListPage expenseList = new ExpenseListPage(Hook.getDriver());
        expenseList.waitUntilLoaded();

        Assert.assertTrue(expenseList.containsAmount(testAmount));

        try {
            expenseList.deleteAmount(testAmount);
        } catch (Exception ignored) {
        }
    }

    @When("user submits expense with empty amount")
    public void userSubmitsExpenseWithEmptyAmount() {
        addExpensePage.selectCategory(category);
        addExpensePage.submit();
    }

    @When("user submits expense with negative amount")
    public void userSubmitsExpenseWithNegativeAmount() {
        addExpensePage.enterAmount("-50");
        addExpensePage.selectCategory(category);
        addExpensePage.submit();
    }

    @When("user submits expense without category")
    public void userSubmitsExpenseWithoutCategory() {
        addExpensePage.enterAmount(testAmount);
        addExpensePage.selectNoCategory();
        addExpensePage.submit();
        addExpensePage.acceptAlertIfPresent();
    }

    @Then("Add Expense form should remain open")
    public void addExpenseFormShouldRemainOpen() {
        Assert.assertTrue(addExpensePage.isFormOpen());
    }
}
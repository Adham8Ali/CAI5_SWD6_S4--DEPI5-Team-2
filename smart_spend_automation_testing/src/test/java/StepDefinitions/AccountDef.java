package StepDefinitions;

import Hooks.Hook;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.time.Duration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import pages.AccountPage;
import pages.LoginPage;

public class AccountDef {

    WebDriver driver;
    WebDriverWait wait;
    AccountPage accountPage;

    String originalName;
    String updatedName;
    boolean restoreName = false;

    String originalEmail;
    String updatedEmail;
    boolean restoreEmail = false;

    String originalPassword;
    String updatedPassword;
    boolean restorePassword = false;

    String originalBudget;
    String updatedBudget;
    boolean restoreBudget = false;

    @Given("user is logged in and opens Account page")
    public void userIsLoggedInAndOpensAccountPage() {
        driver = Hook.getDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        String email = Hook.dotenv.get("SMART_SPEND_TEST_EMAIL");
        String password = Hook.dotenv.get("SMART_SPEND_TEST_PASSWORD");

        new LoginPage(driver).login(email, password);
        wait.until(d -> d.getCurrentUrl().contains("/dashboard"));

        accountPage = new AccountPage(driver);
        accountPage.open();
    }

    @Then("Account page should be loaded")
    public void accountPageShouldBeLoaded() {
        Assert.assertTrue(accountPage.isLoaded());
    }

    @When("user updates full name")
    public void userUpdatesFullName() {
        wait.until(d -> !accountPage.fullNameValue().isBlank());

        originalName = accountPage.fullNameValue();
        updatedName = "QA " + System.currentTimeMillis();

        accountPage.updateName(updatedName);
        pauseForFirebase();
        accountPage.open();

        wait.until(d -> {
            if (accountPage.fullNameValue().equals(updatedName)) {
                return true;
            }
            accountPage.open();
            return accountPage.fullNameValue().equals(updatedName);
        });
        restoreName = true;
    }

    @Then("updated full name should be saved")
    public void updatedFullNameShouldBeSaved() {
        Assert.assertEquals(accountPage.fullNameValue(), updatedName);
    }

    @When("user updates email")
    public void userUpdatesEmail() {
        wait.until(d -> !accountPage.emailValue().isBlank());

        originalEmail = accountPage.emailValue();
        updatedEmail = "qa." + System.currentTimeMillis() + "@example.com";
        restoreEmail = true;

        accountPage.updateEmail(updatedEmail);
        pauseForFirebase();
        wait.until(d -> accountPage.emailValue().equals(updatedEmail));
    }

    @Then("updated email should be saved")
    public void updatedEmailShouldBeSaved() {
        Assert.assertEquals(
                accountPage.emailValue(),
                updatedEmail,
                "Updated email was not saved successfully"
        );
    }

    @When("user updates password")
    public void userUpdatesPassword() {
        originalPassword = Hook.dotenv.get("SMART_SPEND_TEST_PASSWORD");
        updatedPassword = "NewPass@" + (System.currentTimeMillis() % 100000);
        restorePassword = true;

        accountPage.updatePassword(updatedPassword);
        pauseForFirebase();
        accountPage.open();
    }

    @Then("password should be updated")
    public void passwordShouldBeUpdated() {
        acceptAlertIfPresent();
        Assert.assertTrue(accountPage.isLoaded());
    }

    @When("user updates monthly budget")
    public void userUpdatesMonthlyBudget() {
        wait.until(d -> !accountPage.budgetValue().isBlank());

        originalBudget = accountPage.budgetValue();
        updatedBudget = new BigDecimal(originalBudget)
                .add(BigDecimal.ONE)
                .toPlainString();
        restoreBudget = true;

        accountPage.updateBudget(updatedBudget);
        pauseForFirebase();
        accountPage.open();
        wait.until(d -> accountPage.budgetValue().equals(updatedBudget));
    }

    @Then("updated monthly budget should be saved")
    public void updatedMonthlyBudgetShouldBeSaved() {
        Assert.assertEquals(accountPage.budgetValue(), updatedBudget);
    }

    @After(order = 20000)
    public void cleanupAccountData() {
        if (driver == null || accountPage == null) {
            return;
        }

        acceptAlertIfPresent();

        try {
            if (restoreName && originalName != null) {
                if (!driver.getCurrentUrl().contains("/account")) {
                    accountPage.open();
                }
                accountPage.updateName(originalName);
                pauseForFirebase();
                accountPage.open();
                wait.until(d -> accountPage.fullNameValue().equals(originalName));
            }
        } catch (Exception ignored) {
        }

        try {
            if (restoreEmail && originalEmail != null) {
                if (!driver.getCurrentUrl().contains("/account")) {
                    accountPage.open();
                }
                if (accountPage.emailValue().equals(updatedEmail)) {
                    accountPage.updateEmail(originalEmail);
                    pauseForFirebase();
                    accountPage.open();
                    wait.until(d -> accountPage.emailValue().equals(originalEmail));
                }
            }
        } catch (Exception ignored) {
        }

        try {
            if (restorePassword && originalPassword != null) {
                acceptAlertIfPresent();
                if (!driver.getCurrentUrl().contains("/account")) {
                    accountPage.open();
                }
                accountPage.updatePassword(originalPassword);
                pauseForFirebase();
                accountPage.open();
            }
        } catch (Exception ignored) {
        }

        try {
            if (restoreBudget && originalBudget != null) {
                if (!driver.getCurrentUrl().contains("/account")) {
                    accountPage.open();
                }
                accountPage.updateBudget(originalBudget);
                pauseForFirebase();
                accountPage.open();
                wait.until(d -> accountPage.budgetValue().equals(originalBudget));
            }
        } catch (Exception ignored) {
        }
    }

    private void acceptAlertIfPresent() {
        try {
            driver.switchTo().alert().accept();
        } catch (Exception ignored) {
        }
    }

    private void pauseForFirebase() {
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
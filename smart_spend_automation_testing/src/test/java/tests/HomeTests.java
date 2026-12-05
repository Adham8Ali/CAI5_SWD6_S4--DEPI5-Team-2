package tests;

import baseTest.BaseTests;

import org.testng.Assert;
import org.testng.annotations.Test;

import pages.HomePage;
import pages.LoginPage;

public class HomeTests extends BaseTests {

    @Test(groups = {"Smoke", "Regression"})
    public void testDashboardLoadsSuccessfully() {
        Assert.assertTrue(new HomePage(driver).isDashboardDisplayed());
    }

    @Test(groups = {"Smoke", "Regression"})
    public void testDashboardSummaryCardsDisplayed() {
        Assert.assertTrue(new HomePage(driver).areSummaryCardsDisplayed());
    }

    @Test(groups = "Regression")
    public void testRecentTransactionsDisplayed() {
        Assert.assertTrue(new HomePage(driver).isRecentTransactionsDisplayed());
    }

    @Test(groups = {"Smoke", "Regression"})
    public void testLogout() {
        new HomePage(driver).logout();

        wait.until(d -> !d.getCurrentUrl().contains("/dashboard"));

        Assert.assertTrue(new LoginPage(driver).isLoginPage());
    }

    @Test(groups = "Regression")
    public void testViewAllRecentTransactions() {
        new HomePage(driver).viewAllRecentTransactions();

        wait.until(d -> d.getCurrentUrl().contains("/expense-list"));

        Assert.assertTrue(driver.getTitle().contains("Expense List"));
    }
}
package tests;

import baseTest.BaseTests;

import org.testng.Assert;
import org.testng.annotations.Test;

import pages.LoginPage;

import org.openqa.selenium.Alert;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginTests extends BaseTests {

    @Test(groups = {"Smoke", "Regression"})
    public void testLoginWithValidCredentials() {
        LoginPage page = new LoginPage(driver);

        page.login(testEmail(), testPassword());

        wait.until(d -> d.getCurrentUrl().contains("/dashboard"));

        Assert.assertTrue(
                new pages.HomePage(driver).isDashboardDisplayed()
        );
    }

    @Test(groups = "Regression")
    public void testLoginWithInvalidPassword() {
        LoginPage page = new LoginPage(driver);

        page.submit(testEmail(), TestData.uniquePassword());

        Assert.assertTrue(page.isLoginPage());
        Assert.assertFalse(driver.getCurrentUrl().contains("/dashboard"));
    }

    @Test(groups = "Regression")
    public void testLoginWithInvalidEmail() {
        LoginPage page = new LoginPage(driver);

        page.submit(
                "invalid-" + TestData.marker() + "@example.test",
                testPassword()
        );

        Assert.assertTrue(page.isLoginPage());
        Assert.assertFalse(driver.getCurrentUrl().contains("/dashboard"));
    }

    @Test(groups = "Regression")
    public void testLoginWithEmptyFields() {
        LoginPage page = new LoginPage(driver);

        page.submit(null, null);

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());

        Assert.assertEquals(
                alert.getText(),
                "Please enter both email and password."
        );

        alert.accept();

        Assert.assertTrue(page.isLoginPage());
        Assert.assertFalse(driver.getCurrentUrl().contains("/dashboard"));
    }

    @Test(
            groups = "Regression",
            description = "BUG-01: Password visibility toggle does not unmask password"
    )
    public void testPasswordVisibility() {
        LoginPage page = new LoginPage(driver);

        Assert.assertEquals(page.passwordInputType(), "password");

        page.togglePasswordVisibility();

        Assert.assertEquals(page.passwordInputType(), "text");
    }

    @Test(groups = "Regression")
    public void testNavigateToSignUp() {
        LoginPage page = new LoginPage(driver);

        page.openSignUp();

        Assert.assertTrue(new pages.RegisterPage(driver).isRegisterPage());
    }
}
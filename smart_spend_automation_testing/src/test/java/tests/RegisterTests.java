package tests;

import baseTest.BaseTests;

import org.testng.Assert;
import org.testng.annotations.Test;

import pages.RegisterPage;

public class RegisterTests extends BaseTests {

    private RegisterPage page() {
        return new RegisterPage(driver);
    }

    @Test(groups = {"Smoke", "Regression"})
    public void testRegisterWithValidData() {

        String uniqueEmail = TestData.uniqueEmail();
        String disposablePassword = TestData.uniquePassword();

        page().register(
                "Smart Spend Test",
                uniqueEmail,
                disposablePassword,
                disposablePassword
        );

        wait.until(d ->
                d.getCurrentUrl().contains("/dashboard")
        );

        Assert.assertTrue(
                driver.getCurrentUrl().contains("/dashboard"),
                "User should be redirected to Dashboard after successful registration"
        );
    }

    @Test(groups = "Regression")
    public void testRegisterWithExistingEmail() {
        String disposablePassword = TestData.uniquePassword();

        page().register(
                "Existing Test",
                testEmail(),
                disposablePassword,
                disposablePassword
        );

        Assert.assertTrue(page().isRegisterPage());
    }

    @Test(groups = "Regression")
    public void testRegisterWithInvalidEmail() {
        String disposablePassword = TestData.uniquePassword();

        page().register(
                "Invalid Email Test",
                "not-an-email",
                disposablePassword,
                disposablePassword
        );

        Assert.assertTrue(page().isRegisterPage());
    }

    @Test(groups = "Regression")
    public void testRegisterWithEmptyFields() {
        page().submitEmptyForm();

        Assert.assertEquals(
                page().getAlertText(),
                "Please fill in all fields."
        );
    }

    @Test(groups = "Regression")
    public void testRegisterWithMismatchedPasswords() {
        page().register(
                "Mismatch Test",
                TestData.uniqueEmail(),
                TestData.uniquePassword(),
                TestData.uniquePassword()
        );

        Assert.assertEquals(
                page().getAlertText(),
                "Passwords do not match."
        );
    }

    @Test(groups = "Regression")
    public void testNavigateToLogin() {
        page().openLogin();

        Assert.assertTrue(new pages.LoginPage(driver).isLoginPage());
    }
}
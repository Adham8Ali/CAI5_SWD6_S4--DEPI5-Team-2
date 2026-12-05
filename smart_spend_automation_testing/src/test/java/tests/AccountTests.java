package tests;

import baseTest.BaseTests;
import java.math.BigDecimal;

import org.testng.Assert;
import org.testng.annotations.Test;

import pages.AccountPage;

public class AccountTests extends BaseTests {

    @Test(groups = {"Smoke", "Regression"})
    public void testAccountPageLoadsSuccessfully() {
        AccountPage page = new AccountPage(driver);
        page.open();

        Assert.assertTrue(page.isLoaded());
    }

    @Test(groups = "Regression")
    public void testUpdateFullName() {
        AccountPage page = new AccountPage(driver);
        page.open();

        wait.until(d -> !page.fullNameValue().isBlank());

        String originalName = page.fullNameValue();
        String updatedName = "QA " + TestData.marker();
        boolean isUpdated = false;

        try {
            page.updateName(updatedName);
            pauseForFirebase();
            page.open();

            wait.until(d -> page.fullNameValue().equals(updatedName));
            Assert.assertEquals(page.fullNameValue(), updatedName);
            isUpdated = true;

        } finally {
            try {
                driver.switchTo().alert().accept();
            } catch (Exception ignored) {
            }

            if (isUpdated) {
                if (!driver.getCurrentUrl().contains("/account")) {
                    page.open();
                }
                page.updateName(originalName);
                pauseForFirebase();
                page.open();
                wait.until(d -> page.fullNameValue().equals(originalName));
            }
        }
    }

    private void pauseForFirebase() {
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }


    @Test(
            groups = "Regression",
            description = "BUG-02: Updating email on Account page does not persist"
    )
    public void testUpdateEmail() {
        AccountPage page = new AccountPage(driver);
        page.open();

        wait.until(d -> !page.emailValue().isBlank());

        String originalEmail = page.emailValue();
        String updatedEmail = "qa." + TestData.marker() + "@example.com";

        try {
            page.updateEmail(updatedEmail);

            wait.until(d -> page.emailValue().equals(updatedEmail));

            Assert.assertEquals(
                    page.emailValue(),
                    updatedEmail,
                    "Updated email was not saved successfully"
            );

        } finally {
            try {
                if (!driver.getCurrentUrl().contains("/account")) {
                    page.open();
                }

                // Restore only if the new email was actually saved
                if (page.emailValue().equals(updatedEmail)) {
                    page.updateEmail(originalEmail);

                    wait.until(d ->
                            page.emailValue().equals(originalEmail)
                    );
                }

            } catch (Exception cleanupError) {
                System.err.println(
                        "Email cleanup failed: " + cleanupError.getMessage()
                );
            }
        }
    }


    @Test(groups = "Regression")
    public void testUpdatePassword() {
        AccountPage page = new AccountPage(driver);
        page.open();

        String originalPassword = testPassword();
        String updatedPassword = TestData.uniquePassword();

        try {
            page.updatePassword(updatedPassword);
            pauseForFirebase();
            page.open();

            Assert.assertTrue(page.isLoaded());

        } finally {
            try {
                driver.switchTo().alert().accept();
            } catch (Exception ignored) {
            }

            if (!driver.getCurrentUrl().contains("/account")) {
                page.open();
            }

            page.updatePassword(originalPassword);
            pauseForFirebase();
            page.open();
        }
    }

    @Test(groups = "Regression")
    public void testUpdateMonthlyBudget() {
        AccountPage page = new AccountPage(driver);
        page.open();

        wait.until(d -> !page.budgetValue().isBlank());

        String originalBudget = page.budgetValue();

        String updatedBudget = new BigDecimal(originalBudget)
                .add(BigDecimal.ONE)
                .toPlainString();

        try {
            page.updateBudget(updatedBudget);
            page.open();

            wait.until(d -> page.budgetValue().equals(updatedBudget));

            Assert.assertEquals(page.budgetValue(), updatedBudget);

        } finally {
            page.updateBudget(originalBudget);
            page.open();

            wait.until(d -> page.budgetValue().equals(originalBudget));
        }
    }
}
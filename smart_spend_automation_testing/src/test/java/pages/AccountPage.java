package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

public class AccountPage extends BasePage {

    private final By heading = By.xpath("//*[normalize-space()='Account']");
    private final By profileHeading = By.xpath("//*[normalize-space()='Personal Details']");
    private final By updateProfileButton = By.xpath("//button[normalize-space()='Update Profile']");
    private final By saveBudgetButton = By.id("saveBudgetBtn");
    private final By fullName = By.id("accountName");
    private final By email = By.id("accountEmail");
    private final By newPassword = By.id("accountPassword");
    private final By monthlyBudget = By.id("budgetInput");

    public AccountPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        click(By.linkText("Account"));
        visible(heading);

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(d -> !fullNameValue().isBlank());
    }

    public boolean isLoaded() {
        return isVisible(heading) && isVisible(profileHeading);
    }

    public String fullNameValue() {
        return visible(fullName).getAttribute("value");
    }

    public String emailValue() {
        return visible(email).getAttribute("value");
    }

    public String budgetValue() {
        return visible(monthlyBudget).getAttribute("value");
    }

    public void updateName(String name) {
        replaceText(fullName, name);
        click(updateProfileButton);
        waitForSaveRequest();
    }

    public void updateEmail(String email) {
        replaceText(this.email, email);
        click(updateProfileButton);
        waitForSaveRequest();
    }

    public void updatePassword(String password) {
        replaceText(newPassword, password);
        click(updateProfileButton);
        waitForSaveRequest();
    }

    public void updateBudget(String budget) {
        replaceText(monthlyBudget, budget);
        click(saveBudgetButton);
        waitForSaveRequest();
    }

    public boolean isProfileFormDisplayed() {
        return isVisible(fullName)
                && isVisible(email)
                && isVisible(newPassword)
                && isVisible(updateProfileButton);
    }

    private void replaceText(By locator, String value) {
        WebElement element = visible(locator);
        element.click();
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);

        if (value != null) {
            element.sendKeys(value);
        }
    }

    private void waitForSaveRequest() {
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
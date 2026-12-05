package pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class RegisterPage extends BasePage {

    private final By fullName = By.id("regName");
    private final By email = By.id("regEmail");
    private final By password = By.id("regPassword");
    private final By confirmPassword = By.id("regConfirmPassword");

    private final By registerButton =
            By.xpath("//button[normalize-space()='Create an account']");

    private final By loginLink = By.linkText("Login");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void register(
            String name,
            String emailAddress,
            String passwordValue,
            String confirmation
    ) {
        type(fullName, name);
        type(email, emailAddress);
        type(password, passwordValue);
        type(confirmPassword, confirmation);
        click(registerButton);
    }

    public void submitEmptyForm() {
        click(registerButton);
    }

    public void openLogin() {
        click(loginLink);
    }

    public String getAlertText() {
        wait.until(ExpectedConditions.alertIsPresent());

        Alert alert = driver.switchTo().alert();
        String message = alert.getText();
        alert.accept();

        return message;
    }

    public boolean isRegisterPage() {
        return isVisible(
                By.xpath("//*[normalize-space()='Create your Smart Spend account']")
        );
    }

    public String emailInputType() {
        return visible(email).getAttribute("type");
    }
}
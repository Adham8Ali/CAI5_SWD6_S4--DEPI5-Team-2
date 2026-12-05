package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final By email = By.id("loginEmail");
    private final By password = By.id("loginPassword");
    private final By loginButton = By.id("loginBtn");
    private final By signUpLink = By.linkText("Sign up");

    private final By passwordToggle =
            By.xpath("//input[@placeholder='Enter your password']/following-sibling::*[last()]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void login(String emailAddress, String passwordValue) {
        type(email, emailAddress);
        type(password, passwordValue);
        click(loginButton);
    }

    public void submit(String emailAddress, String passwordValue) {
        if (emailAddress != null) {
            type(email, emailAddress);
        }

        if (passwordValue != null) {
            type(password, passwordValue);
        }

        click(loginButton);
    }

    public void openSignUp() {
        click(signUpLink);
    }

    public void togglePasswordVisibility() {
        click(passwordToggle);
    }

    public String passwordInputType() {
        return visible(password).getAttribute("type");
    }

    public boolean isLoginPage() {
        return isVisible(
                By.xpath("//*[normalize-space()='Welcome back to Smart Spend']")
        );
    }
}
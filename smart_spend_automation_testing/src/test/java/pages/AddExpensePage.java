package pages;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class AddExpensePage extends BasePage {

    private final By amount = By.id("newExpenseAmount");
    private final By category = By.id("newExpenseCategory");
    private final By date = By.id("newExpenseDate");
    private final By addButton = By.id("btnConfirmAdd");
    private final By budgetRequiredPopup = By.xpath("//*[normalize-space()='الراتب مطلوب']");
    private final By closePopupButton = By.xpath("//button[normalize-space()='إغلاق']");

    public AddExpensePage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        HomePage home = new HomePage(driver);
        wait.until(d -> home.isDashboardDisplayed());
        sleepSilently(1500);
        home.openAddExpense();

        boolean isBudgetPopupVisible = driver.findElements(budgetRequiredPopup)
                .stream()
                .anyMatch(WebElement::isDisplayed);

        if (isBudgetPopupVisible) {
            click(closePopupButton);
            sleepSilently(1500);
            home.openAddExpense();
        }

        visible(amount);
    }

    public void addExpense(String amountValue, String categoryValue) {
        type(amount, amountValue);
        new Select(visible(category)).selectByVisibleText(categoryValue);
        click(addButton);
    }

    public void enterAmount(String amountValue) {
        type(amount, amountValue);
    }

    public void selectCategory(String categoryValue) {
        new Select(visible(category)).selectByVisibleText(categoryValue);
    }

    public void selectNoCategory() {
        Select select = new Select(visible(category));
        WebElement firstOption = select.getOptions().get(0);

        if (firstOption.isEnabled() && !firstOption.isSelected()) {
            select.selectByIndex(0);
        }
    }

    public void submit() {
        click(addButton);
    }

    public String acceptAlertIfPresent() {
        String firstAlertText = null;
        Duration waitTime = Duration.ofSeconds(2);

        while (true) {
            try {
                Alert alert = new WebDriverWait(driver, waitTime)
                        .until(ExpectedConditions.alertIsPresent());

                if (firstAlertText == null) {
                    firstAlertText = alert.getText();
                }

                alert.accept();
                sleepSilently(400);
                waitTime = Duration.ofSeconds(1);

            } catch (TimeoutException e) {
                break;
            }
        }

        return firstAlertText;
    }

    public boolean isFormDisplayed() {
        return isVisible(amount)
                && isVisible(category)
                && isVisible(date);
    }

    public boolean isFormOpen() {
        acceptAlertIfPresent();
        return isVisible(addButton);
    }

    public String currentAmount() {
        return visible(amount).getAttribute("value");
    }

    private void sleepSilently(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
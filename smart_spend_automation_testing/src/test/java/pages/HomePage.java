package pages;

import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class HomePage extends BasePage {

    private final By logoutButton = By.id("logoutBtnNav");
    private final By addExpenseButton = By.id("openAddExpenseBtn");
    private final By spendingCard = By.xpath("//*[normalize-space()='Monthly Spending']");
    private final By budgetCard = By.xpath("//*[normalize-space()='Monthly Budget']");
    private final By recentTransactionsHeading = By.xpath("//*[normalize-space()='Recent Transactions']");
    private final By recentViewAll = By.cssSelector("a[href='expense-list.html']");
    private final By categoriesViewAll = By.cssSelector("a.view-all[href='#']");
    private final By dashboardChart = By.id("lineChart");
    private final By transactionRows = By.cssSelector("table tbody tr");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public boolean isDashboardDisplayed() {
        return isVisible(spendingCard) && isVisible(recentTransactionsHeading);
    }

    public boolean areSummaryCardsDisplayed() {
        return isVisible(spendingCard) && isVisible(budgetCard);
    }

    public boolean isSpendingChartDisplayed() {
        return isVisible(dashboardChart);
    }

    public int recentTransactionCount() {
        return driver.findElements(transactionRows).size();
    }

    public boolean isRecentTransactionsDisplayed() {
        return isVisible(recentTransactionsHeading) && recentTransactionCount() > 0;
    }

    public void logout() {
        click(logoutButton);
    }

    public void viewAllRecentTransactions() {
        click(recentViewAll);
    }

    public void openDashboard() {
        click(By.linkText("Home"));
    }

    public void viewAllCategories() {
        click(categoriesViewAll);
    }

    public String categoryBreakdownText() {
        WebElement heading = visible(
                By.xpath("//*[normalize-space()='Category Breakdown']")
        );

        return heading.findElement(By.xpath("..")).getText();
    }

    public void openAddExpense() {
        click(addExpenseButton);
    }

    public boolean containsExpenseAmount(String amount) {
        String displayedAmount = String.format(
                Locale.US,
                "%,.2f",
                Double.parseDouble(amount)
        );

        return !driver.findElements(
                By.xpath("//table//tr[contains(normalize-space(.),'" + displayedAmount + "')]")
        ).isEmpty();
    }

    public void deleteExpenseByAmount(String amount) {
        String displayedAmount = String.format(
                Locale.US,
                "%,.2f",
                Double.parseDouble(amount)
        );

        By rowLocator = By.xpath(
                "//table//tr[contains(normalize-space(.),'" + displayedAmount + "')]"
        );

        WebElement row = visible(rowLocator);

        List<WebElement> deleteIcons = row.findElements(
                By.cssSelector("svg[data-lucide='trash-2']")
        );

        if (deleteIcons.isEmpty()) {
            throw new IllegalStateException(
                    "The transaction row does not expose its observed delete action."
            );
        }

        deleteIcons.get(0).click();
        click(By.id("btnConfirmDelete"));
        wait.until(d -> d.findElements(rowLocator).isEmpty());
    }

    public String pagePath() {
        return driver.getCurrentUrl().split("#", 2)[0];
    }

    public boolean hasSignInNavigation() {
        return isVisible(By.linkText("Log In"));
    }
}
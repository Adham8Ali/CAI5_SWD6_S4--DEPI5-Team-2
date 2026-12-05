package pages;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class ExpenseListPage extends BasePage {

    private final By heading = By.xpath("//*[normalize-space()='Expense List']");
    private final By search = By.id("searchInput");
    private final By sort = By.id("sortSelect");
    private final By rows = By.cssSelector("table tbody tr");
    private final By editAmount = By.id("editAmountInput");
    private final By saveEdit = By.id("btnConfirmEdit");
    private final By confirmDelete = By.id("btnConfirmDelete");
    private final By editModal = By.id("editModal");
    private final By deleteModal = By.id("deleteModal");

    public ExpenseListPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        click(By.linkText("Expense List"));
        visible(heading);
    }

    public boolean isLoaded() {
        return isVisible(heading)
                && isVisible(search)
                && isVisible(sort);
    }

    public void searchFor(String value) {
        type(search, value);
    }

    public String searchValue() {
        return visible(search).getAttribute("value");
    }

    public void sortByAmount() {
        new Select(visible(sort)).selectByVisibleText("Sort by Amount");
    }

    public String selectedSort() {
        return new Select(visible(sort)).getFirstSelectedOption().getText().trim();
    }

    public void waitUntilLoaded() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//td[normalize-space()='Loading expenses...']")));
    }

    public List<WebElement> expenseRows() {
        return driver.findElements(rows);
    }

    public boolean containsAmount(String amount) {
        return !driver.findElements(expenseRow(amount)).isEmpty();
    }

    public int matchingRows(String value) {
        return driver.findElements(
                By.xpath("//table//tbody/tr[contains(.,'" + value + "')]")
        ).size();
    }

    public List<BigDecimal> amountValues() {
        List<BigDecimal> amounts = new ArrayList<>();

        for (WebElement row : expenseRows()) {
            List<WebElement> cells = row.findElements(By.tagName("td"));

            if (cells.size() > 1) {
                String value = cells.get(1).getText()
                        .replace("$", "")
                        .replace(",", "")
                        .trim();

                if (!value.isEmpty()) {
                    amounts.add(new BigDecimal(value));
                }
            }
        }

        return amounts;
    }

    public void editAmount(String currentAmount, String updatedAmount) {
        WebElement row = visible(expenseRow(currentAmount));

        By editBtnLocator = By.xpath(
                ".//button[contains(@class, 'edit') or .//*[contains(@class, 'pencil') or @data-lucide='pencil'] or position()=1]"
        );

        WebElement editBtn = wait.until(
                ExpectedConditions.presenceOfNestedElementLocatedBy(row, editBtnLocator)
        );

        editBtn.click();

        type(editAmount, updatedAmount);
        click(saveEdit);

        wait.until(ExpectedConditions.invisibilityOfElementLocated(editModal));
        wait.until(d -> !containsAmount(currentAmount) && containsAmount(updatedAmount));
    }

    public void deleteAmount(String amount) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(editModal));

        WebElement row = visible(expenseRow(amount));

        By deleteBtnLocator = By.xpath(
                ".//button[contains(@class, 'delete') or .//*[contains(@class, 'trash') or @data-lucide='trash-2'] or position()=last()]"
        );

        WebElement deleteBtn = wait.until(
                ExpectedConditions.elementToBeClickable(row.findElement(deleteBtnLocator))
        );

        deleteBtn.click();

        click(confirmDelete);

        wait.until(ExpectedConditions.invisibilityOfElementLocated(deleteModal));
        wait.until(d -> !containsAmount(amount));
    }

    private By expenseRow(String amount) {

        String normalizedAmount = new BigDecimal(
                amount.replace(",", "").replace("$", "").trim()
        ).setScale(2).toPlainString();

        return By.xpath(
                "//table//tbody/tr[contains(" +
                        "translate(normalize-space(.), ',', ''), " +
                        "'$" + normalizedAmount + "')]"
        );
    }
}
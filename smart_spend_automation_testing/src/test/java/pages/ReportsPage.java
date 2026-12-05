package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ReportsPage extends BasePage {

    private final By heading = By.xpath("//*[normalize-space()='Reports']");
    private final By spendingTrend = By.xpath("//*[normalize-space()='Spending Trend']");
    private final By categories = By.xpath("//*[normalize-space()='Category Breakdown']");
    private final By categoryViewAll = By.cssSelector("a.view-all[href='#']");
    private final By aiTipButton = By.id("btnAnalyzeAI");
    private final By chart = By.id("lineChart");

    public ReportsPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        click(By.linkText("Reports"));
        visible(heading);
    }

    public boolean isLoaded() {
        return isVisible(heading);
    }

    public boolean areSummaryLabelsDisplayed() {
        return isVisible(By.xpath("//*[normalize-space()='Biggest Spending']"))
                && isVisible(By.xpath("//*[normalize-space()='Total Savings']"))
                && isVisible(By.xpath("//*[normalize-space()='Monthly Average']"));
    }

    public boolean isSpendingTrendDisplayed() {
        return isVisible(spendingTrend) && isVisible(chart);
    }

    public boolean isCategoryBreakdownDisplayed() {
        return isVisible(categories);
    }

    public void viewAllCategories() {
        click(categoryViewAll);
    }

    public String categoryBreakdownText() {
        return visible(categories).findElement(By.xpath("..")).getText();
    }

    public boolean isAiTipButtonDisplayed() {
        return isVisible(aiTipButton) && visible(aiTipButton).isEnabled();
    }

    public String pageUrl() {
        return driver.getCurrentUrl().split("#", 2)[0];
    }
}
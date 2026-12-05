package tests;

import baseTest.BaseTests;

import org.testng.Assert;
import org.testng.annotations.Test;

import pages.ReportsPage;

public class ReportsTests extends BaseTests {

    private ReportsPage openReports() {
        ReportsPage page = new ReportsPage(driver);
        page.open();

        return page;
    }

    @Test(groups = {"Smoke", "Regression"})
    public void testReportsPageLoadsSuccessfully() {
        Assert.assertTrue(openReports().isLoaded());
    }

    @Test(groups = "Regression")
    public void testReportSummaryDisplayed() {
        Assert.assertTrue(openReports().areSummaryLabelsDisplayed());
    }

    @Test(groups = "Regression")
    public void testSpendingTrendChartDisplayed() {
        Assert.assertTrue(openReports().isSpendingTrendDisplayed());
    }

    @Test(groups = "Regression")
    public void testCategoryBreakdownDisplayed() {
        Assert.assertTrue(openReports().isCategoryBreakdownDisplayed());
    }

    @Test(groups = "Regression")
    public void testAITipButton() {
        Assert.assertTrue(openReports().isAiTipButtonDisplayed());
    }
}
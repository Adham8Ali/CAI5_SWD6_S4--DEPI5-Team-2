package baseTest;

import io.github.cdimascio.dotenv.Dotenv;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import pages.HomePage;
import pages.LoginPage;
import pages.ExpenseListPage;

public abstract class BaseTests {

    protected static final String APP_URL =
            "https://smart-spend-ab121-af296.web.app/";

    protected WebDriver driver;
    protected WebDriverWait wait;

    private String email;
    private String password;

    @BeforeMethod
    public void setUp(Method method) {

        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();

        Map<String, String> environment = System.getenv();

        email = environment.getOrDefault(
                "SMART_SPEND_TEST_EMAIL",
                dotenv.get("SMART_SPEND_TEST_EMAIL")
        );

        password = environment.getOrDefault(
                "SMART_SPEND_TEST_PASSWORD",
                dotenv.get("SMART_SPEND_TEST_PASSWORD")
        );

        EdgeOptions options = new EdgeOptions();
        options.addArguments("--log-level=3");

        driver = new EdgeDriver(options);

        driver.manage().window().maximize();

        driver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(30));

        driver.manage().timeouts()
                .implicitlyWait(Duration.ZERO);

        wait = new WebDriverWait(driver, Duration.ofSeconds(12));

        driver.get(APP_URL);

        String className = method.getDeclaringClass().getSimpleName();

        if (className.equals("RegisterTests")) {

            new LoginPage(driver).openSignUp();

        } else if (!className.equals("LoginTests")) {

            if (email == null || email.isBlank()
                    || password == null || password.isBlank()) {

                throw new IllegalStateException(
                        "Missing credentials! Configure " +
                                "SMART_SPEND_TEST_EMAIL and " +
                                "SMART_SPEND_TEST_PASSWORD in the .env file."
                );
            }

            new LoginPage(driver).login(email, password);

            wait.until(d ->
                    d.getCurrentUrl().contains("/dashboard")
            );
        }
    }

    protected String testEmail() {
        return email;
    }

    protected String testPassword() {
        return password;
    }

    protected void cleanupExpenseOnDashboard(String amount) {

        ExpenseListPage expenseList = new ExpenseListPage(driver);

        // Navigate to Expense List if not already there.
        if (!driver.getCurrentUrl().contains("expense-list.html")) {

            HomePage home = new HomePage(driver);

            if (!driver.getCurrentUrl().contains("/dashboard")) {

                home.openDashboard();

                wait.until(d ->
                        d.getCurrentUrl().contains("/dashboard")
                );
            }

            home.viewAllRecentTransactions();
        }

        // Wait until Expense List is loaded.
        wait.until(d -> expenseList.isLoaded());

        expenseList.waitUntilLoaded();

        // Delete the expense only if it exists.
        if (expenseList.containsAmount(amount)) {

            expenseList.deleteAmount(amount);
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {

        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
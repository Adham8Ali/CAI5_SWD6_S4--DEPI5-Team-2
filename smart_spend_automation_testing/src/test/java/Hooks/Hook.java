package Hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.github.cdimascio.dotenv.Dotenv;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;

public class Hook {

    private static WebDriver driver;
    public static Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

    @Before
    public void setUp() {
        driver = new EdgeDriver();
        driver.manage().window().maximize();
        driver.get("https://smart-spend-ab121-af296.web.app/");
    }

    @After
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    public static WebDriver getDriver() {
        return driver;
    }
}
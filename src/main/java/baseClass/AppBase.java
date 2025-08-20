package baseClass;

import appUtils.ConfigReader;
import browserConfig.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;

public class AppBase {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        String url = ConfigReader.get("baseURL");
        DriverFactory.launchBrowser(url);
        driver = DriverFactory.getDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitBrowser();
    }

    public WebDriver getDriver() {
        return driver;
    }
}

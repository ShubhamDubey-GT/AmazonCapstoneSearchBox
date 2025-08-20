package browserConfig;

import appUtils.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import io.github.bonigarcia.wdm.WebDriverManager;
import java.time.Duration;

public class DriverFactory {

    static WebDriver webDriver = null;
    private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    public static WebDriver getDriver() { return driver.get(); }

    public static void launchBrowser(String url) {
        WebDriverManager.chromedriver().browserVersion("139").setup();

        ChromeOptions options = new ChromeOptions();
        String braveBinary = ConfigReader.get("brave.binary");
        if (braveBinary != null && !braveBinary.isEmpty()) {
            options.setBinary(braveBinary);
        }
        if (ConfigReader.getBool("incognito", true)) options.addArguments("--incognito");
        if (ConfigReader.getBool("window.maximize", true)) options.addArguments("--start-maximized");

        webDriver = new ChromeDriver(options);

        // timeouts from config
        int pageLoad = ConfigReader.getInt("page.load.timeout.seconds", 60);
        webDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoad));

        driver.set(webDriver);
        webDriver.get(url);
    }

    public static void quitBrowser() {
        if (driver.get() != null) {
            driver.get().quit();
            driver.remove();
        }
    }
}

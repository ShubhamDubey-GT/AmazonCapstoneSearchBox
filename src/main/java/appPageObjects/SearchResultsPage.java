package appPageObjects;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SearchResultsPage {
    private WebDriver driver;
    private WebDriverWait wait;

    private By resultsGrid = By.cssSelector("div.s-main-slot div[data-component-type='s-search-result']");

    private By noResultsMsg = By.xpath("//span[contains(.,'No results') or contains(.,\"did not match any products\")]");

    public SearchResultsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public boolean hasResults() {
        try {
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(resultsGrid));
            return driver.findElements(resultsGrid).size() > 0;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean hasNoResultsMessage() {
        return !driver.findElements(noResultsMsg).isEmpty();
    }

    public String title() {
        return driver.getTitle();
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }
}

package appPageObjects;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.Dimension;

import java.time.Duration;
import java.util.List;

public class AmazonHomePage {
    private WebDriver driver;
    private WebDriverWait wait;

    private By searchBox = By.id("twotabsearchtextbox");
    private By searchBtn = By.id("nav-search-submit-button");

    private By suggestionItems = By.cssSelector("div.s-suggestion-container div.s-suggestion");
    private By departmentDropdown = By.id("searchDropdownBox");

    public AmazonHomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void enterSearchText(String text) {
        WebElement box = wait.until(ExpectedConditions.visibilityOfElementLocated(searchBox));
        box.clear();
        box.sendKeys(text);
    }

    public void submitByClick() {
        WebElement searchButtonElement = driver.findElement(searchBtn);
        searchButtonElement.click();
    }

    public void submitByEnter() {
        WebElement searchBoxElement = driver.findElement(searchBox);
        searchBoxElement.sendKeys(Keys.ENTER);
    }

    public boolean suggestionsVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(suggestionItems));
            return driver.findElements(suggestionItems).size() > 0;
        } catch (TimeoutException | StaleElementReferenceException e) {
            return false;
        }
    }


    public int suggestionsCount() {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(suggestionItems));

            List<WebElement> items = driver.findElements(suggestionItems);
            return items.size();
        } catch (TimeoutException e) {
            return 0;
        } catch (StaleElementReferenceException e) {
            List<WebElement> items = driver.findElements(suggestionItems);
            return items.size();
        }
    }

    public int safeSuggestionsCount() {
        int attempts = 0;
        while (attempts < 3) {
            try {
                return suggestionsCount();
            } catch (StaleElementReferenceException e) {
                attempts++;
            }
        }
        return 0;
    }

    public void selectFirstSuggestion() {
        List<WebElement> items = driver.findElements(suggestionItems);
        if (!items.isEmpty()) {
            items.get(0).click();
        } else {
            throw new NoSuchElementException("No suggestions available");
        }
    }

    public String getSearchBoxValue() {
        return driver.findElement(searchBox).getAttribute("value");
    }

    public void copySearchBox() {
        WebElement box = driver.findElement(searchBox);
        box.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        box.sendKeys(Keys.chord(Keys.CONTROL, "c"));
    }

    public void pasteSearchBox() {
        WebElement box = driver.findElement(searchBox);
        box.clear();
        box.sendKeys(Keys.chord(Keys.CONTROL, "v"));
    }


    public void selectDepartment(String deptName) {
        WebElement dropdown = driver.findElement(departmentDropdown);
        Select select = new Select(dropdown);
        select.selectByVisibleText(deptName);
    }

    public Dimension getDepartmentDropdownSize() {
        WebElement dropdown = driver.findElement(departmentDropdown);
        return dropdown.getSize();
    }

    public void selectSuggestionByIndex(int index) {
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(suggestionItems));
        List<WebElement> items = driver.findElements(suggestionItems);
        if (items.size() > index) {
            items.get(index).click();
        } else {
            throw new NoSuchElementException("Suggestion at index " + index + " not found");
        }
    }
}

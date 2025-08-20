package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import appPageObjects.AmazonHomePage;
import appPageObjects.SearchResultsPage;
import baseClass.ReportBase;
import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;
import appUtils.ConfigReader;
import org.openqa.selenium.Dimension;


public class AmazonSearchBoxTests extends ReportBase {

    private static final Logger logger = Logger.getLogger(AmazonSearchBoxTests.class);

    static {
        PropertyConfigurator.configure("src/main/java/configTestData/log4j.properties");
    }

    private void logAndPass(String msg) {
        logger.info(msg);
        test.pass(msg);
    }

    private AmazonHomePage home() {
        return new AmazonHomePage(driver);
    }

    private SearchResultsPage results() {
        return new SearchResultsPage(driver);
    }

    @Test(priority = 1)
    public void validProductSearch() {
        home().enterSearchText(ConfigReader.get("search.valid"));
        home().submitByClick();
        Assert.assertTrue(results().hasResults(), "No results");
        Assert.assertTrue(results().title().toLowerCase().contains("iphone"));
        logAndPass("Valid search passed");
    }

    @Test(priority = 2)
    public void emptySearchNoNavigation() {
        String before = driver.getCurrentUrl();
        home().enterSearchText(ConfigReader.get("search.empty"));
        home().submitByClick();
        String after = driver.getCurrentUrl();
        Assert.assertEquals(after, before, "Navigation occurred");
        logAndPass("Empty search handled");
    }

    @Test(priority = 3)
    public void singleCharSuggestionsVisible() {
        home().enterSearchText(ConfigReader.get("search.singleChar"));
        Assert.assertTrue(home().suggestionsVisible(), "No suggestions");
        logAndPass("Single char suggestions shown");
    }

    @Test(priority = 4)
    public void selectFromSuggestionsNavigates() {
        home().enterSearchText("sh");
        Assert.assertTrue(home().suggestionsVisible(), "No suggestions");
        home().selectFirstSuggestion();
        Assert.assertTrue(results().hasResults() || results().title().length() > 0, "No navigation");
        logAndPass("Suggestion selection worked");
    }

    @Test(priority = 5)
    public void twoCharRefinesSuggestions() {
        home().enterSearchText("t");
        int count1 = home().safeSuggestionsCount();

        home().enterSearchText(ConfigReader.get("search.twoChar"));
        int count2 = home().safeSuggestionsCount();

        Assert.assertTrue(count2 <= count1 && count2 > 0, "Refined suggestions not working correctly");

        logAndPass("Refinement passed (t=" + count1 + ", tv=" + count2 + ")");
    }

    @Test(priority = 6)
    public void randomStringAndNoResults() {
        home().enterSearchText(ConfigReader.get("search.random"));
        home().submitByClick();
        Assert.assertTrue(!results().hasResults() || results().hasNoResultsMessage(), "Unexpected results");
        logAndPass("Gibberish search handled");
    }

    @Test(priority = 7)
    public void longStringUnder650Loads() {
        StringBuilder sb = new StringBuilder();
        while (sb.length() < 500) sb.append(ConfigReader.get("search.longKey"));
        home().enterSearchText(sb.toString());
        home().submitByClick();
        Assert.assertTrue(results().title().length() > 0, "No results page");
        logAndPass("Long string search passed");
    }

    @Test(priority = 8)
    public void crossDepartmentProductSuggestion() {
        String department = ConfigReader.get("department.name");
        String productName = ConfigReader.get("product.name");

        home().selectDepartment(department);
        home().enterSearchText(productName);
        Assert.assertTrue(home().suggestionsVisible(), "No suggestions appeared for: " + productName);
        home().selectSuggestionByIndex(0);

        String selectedValue = home().getSearchBoxValue();
        Assert.assertTrue(selectedValue.toLowerCase().contains(productName.toLowerCase()),
                "Selected suggestion does not match typed product name");
        System.out.println("Selected product: " + selectedValue);
    }


    @Test(priority = 9)
    public void copyPasteSearchBox() {
        home().enterSearchText(ConfigReader.get("search.copyPaste"));
        home().copySearchBox();
        home().pasteSearchBox();
        String value = home().getSearchBoxValue();
        Assert.assertTrue(value != null && !value.isEmpty(), "Paste failed");
        logAndPass("Copy-paste passed");
    }

    @Test(priority = 10)
    public void departmentDropdownResizesWithText() throws InterruptedException {
        String deptShort = ConfigReader.get("department.short");
        String deptLong = ConfigReader.get("department.long");

        home().selectDepartment(deptShort);
        Thread.sleep(500);
        Dimension sizeShort = home().getDepartmentDropdownSize();
        System.out.println("Size with '" + deptShort + "': " + sizeShort);

        home().selectDepartment(deptLong);
        Thread.sleep(500);
        Dimension sizeLong = home().getDepartmentDropdownSize();
        System.out.println("Size with '" + deptLong + "': " + sizeLong);

        Assert.assertTrue(sizeLong.getWidth() >= sizeShort.getWidth(),
                "Department dropdown did not resize correctly with longer text");
    }

}

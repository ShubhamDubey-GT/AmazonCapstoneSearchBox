package baseClass;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.lang.reflect.Method;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ReportBase extends AppBase {

    protected static ExtentReports extent;
    protected static ExtentTest test;

    @BeforeSuite
    public void setupExtent() {
        ExtentSparkReporter reporter = new ExtentSparkReporter("Reports/AmazonSearchReport.html");
        extent = new ExtentReports();
        extent.attachReporter(reporter);
    }

    @BeforeMethod
    public void startTest(Method method) {
        test = extent.createTest(method.getName())
                .assignAuthor("Shubham Dubey")
                .assignCategory("Regression")
                .assignDevice("Chrome");
    }

    @AfterMethod
    public void captureResult(ITestResult result) throws IOException {
        String screenshotPath = takeScreenshot(driver, result.getName());
        var handleScreenshot = com.aventstack.extentreports.MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build();

        if (result.getStatus() == ITestResult.FAILURE) {
            test.fail("Test Failed: " + result.getThrowable(), handleScreenshot);
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            test.pass("Test Passed"+ result.getThrowable(), handleScreenshot);
        } else if (result.getStatus() == ITestResult.SKIP) {
            test.skip("Test Skipped"+ result.getThrowable(),handleScreenshot);
        }
    }

    @AfterSuite
    public void tearDownExtent() {
        extent.flush();
        driver.quit();
    }

    private String takeScreenshot(WebDriver driver, String testName) throws IOException {
        File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String destPath = "Reports/screenshots/" + testName + "_" + timeStamp + ".png";
        File dest = new File(destPath);
        dest.getParentFile().mkdirs();
        Files.copy(src.toPath(), dest.toPath());
        return destPath;
    }
}

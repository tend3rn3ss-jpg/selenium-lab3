package lab;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Set;

abstract class BrowserTest {
    protected static final String THE_INTERNET = "https://the-internet.herokuapp.com";

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeEach
    void openChrome() {
        ChromeOptions options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments("--window-size=1440,1000");
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
        wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    @AfterEach
    void closeChrome() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void switchToNewTab(Set<String> oldTabs) {
        wait.until(ExpectedConditions.numberOfWindowsToBe(oldTabs.size() + 1));
        String newTab = driver.getWindowHandles().stream()
                .filter(handle -> !oldTabs.contains(handle))
                .findFirst()
                .orElseThrow();
        driver.switchTo().window(newTab);
    }

    protected void screenshot(String name, WebElement focus) {
        if (!Boolean.getBoolean("screenshots")) {
            return;
        }
        if (focus != null) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center'});", focus);
        }

        Path directory = Path.of("target", "screenshots");
        try {
            Files.createDirectories(directory);
            Files.write(directory.resolve(name + ".png"),
                    ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
        } catch (IOException error) {
            throw new UncheckedIOException("Could not save screenshot " + name, error);
        }
    }
}

package lab;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DynamicLoadingTest extends BrowserTest {
    @Test
    void waitsForHelloWorldAfterStart() {
        driver.get(THE_INTERNET + "/dynamic_loading");
        click(By.partialLinkText("Example 2:"));
        click(By.cssSelector("#start button"));

        By result = By.cssSelector("#finish h4");
        wait.until(ExpectedConditions.textToBePresentInElementLocated(result, "Hello World!"));
        assertEquals("Hello World!", visible(result).getText());
        screenshot("05-hello-world", null);
    }
}

package lab;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NewTabTest extends BrowserTest {
    private static final By HEADING = By.cssSelector(".example h3");

    @Test
    void switchesToNewTabThenReturnsToOriginal() {
        driver.get(THE_INTERNET + "/windows");
        String originalTab = driver.getWindowHandle();
        Set<String> oldTabs = driver.getWindowHandles();

        click(By.linkText("Click Here"));
        switchToNewTab(oldTabs);
        assertEquals("New Window", visible(HEADING).getText());
        screenshot("03a-new-tab", null);

        driver.close();
        driver.switchTo().window(originalTab);
        assertEquals(oldTabs, driver.getWindowHandles());
        assertEquals("Opening a new window", visible(HEADING).getText());
        screenshot("03b-original-tab", null);
    }
}

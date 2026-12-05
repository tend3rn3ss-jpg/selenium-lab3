package lab;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DialogsTest extends BrowserTest {
    @Test
    void acceptsAlertAndConfirmAndEntersTextInPrompt() {
        driver.get(THE_INTERNET + "/javascript_alerts");

        openDialog("Click for JS Alert", "I am a JS Alert").accept();
        verifyResult("You successfully clicked an alert", "04a-alert");

        openDialog("Click for JS Confirm", "I am a JS Confirm").accept();
        verifyResult("You clicked: Ok", "04b-confirm");

        String input = "Selenium Lab 3";
        Alert prompt = openDialog("Click for JS Prompt", "I am a JS prompt");
        prompt.sendKeys(input);
        prompt.accept();
        verifyResult("You entered: " + input, "04c-prompt");
    }

    private Alert openDialog(String buttonText, String dialogText) {
        click(By.xpath("//button[normalize-space(.)='" + buttonText + "']"));
        Alert dialog = wait.until(ExpectedConditions.alertIsPresent());
        assertEquals(dialogText, dialog.getText());
        return dialog;
    }

    private void verifyResult(String expected, String screenshotName) {
        assertEquals(expected, visible(By.id("result")).getText());
        screenshot(screenshotName, null);
    }
}

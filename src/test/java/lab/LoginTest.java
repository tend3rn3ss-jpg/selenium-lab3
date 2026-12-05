package lab;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginTest extends BrowserTest {
    private static final String USERNAME = "tomsmith";
    private static final String PASSWORD = "SuperSecretPassword!";
    private static final By FLASH = By.id("flash");

    @Test
    void signsInWithValidCredentials() {
        signIn(USERNAME, PASSWORD);

        wait.until(ExpectedConditions.urlContains("/secure"));
        verifyMessage("You logged into a secure area!", "02a-login-success");
    }

    @Test
    void rejectsIncorrectPassword() {
        signIn(USERNAME, "wrong-password");

        wait.until(ExpectedConditions.urlContains("/login"));
        verifyMessage("Your password is invalid!", "02b-login-invalid-password");
    }

    @Test
    void rejectsIncorrectUsername() {
        signIn("invalid-user", PASSWORD);

        wait.until(ExpectedConditions.urlContains("/login"));
        verifyMessage("Your username is invalid!", "02c-login-invalid-username");
    }

    private void signIn(String username, String password) {
        driver.get(THE_INTERNET + "/login");
        visible(By.id("username")).sendKeys(username);
        visible(By.id("password")).sendKeys(password);
        click(By.cssSelector("button[type=submit]"));
    }

    private void verifyMessage(String expected, String screenshotName) {
        WebElement flash = visible(FLASH);
        assertTrue(flash.getText().contains(expected), flash::getText);
        screenshot(screenshotName, null);
    }
}

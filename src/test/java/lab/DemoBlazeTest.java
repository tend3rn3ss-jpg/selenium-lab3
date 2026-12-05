package lab;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

class DemoBlazeTest extends BrowserTest {
    private static final String PRODUCT = "MacBook air";
    private static final String PRICE = "$700";
    private static final By CATALOG_LINK = By.cssSelector("#tbodyid .card-title a");
    private static final By PRODUCT_LINK = By.xpath(
            "//*[@id='tbodyid']//a[normalize-space(.)='MacBook air']");
    private static final By NEXT = By.id("next2");

    @Test
    void checksPriceAfterNextAndAddsMacBookToCart() {
        driver.get("https://www.demoblaze.com/");
        visible(CATALOG_LINK);
        click(By.linkText("Laptops"));
        // Wait for the category response before pressing Next.
        WebElement firstLaptop = visible(PRODUCT_LINK);
        click(NEXT);
        // The product can also be present before Next. Wait for the old card to be replaced.
        wait.until(ExpectedConditions.stalenessOf(firstLaptop));

        WebElement product = visible(PRODUCT_LINK);
        WebElement card = product.findElement(By.xpath("ancestor::div[contains(@class,'card-block')]"));
        assertEquals(PRICE, card.findElement(By.tagName("h5")).getText());
        screenshot("07a-catalog-after-next", product);
        product.click();

        WebElement name = visible(By.cssSelector("h2.name"));
        assertEquals(PRODUCT, name.getText());
        WebElement price = visible(By.cssSelector("h3.price-container"));
        assertEquals(PRICE, price.getText().split("\\s+", 2)[0]);
        screenshot("07b-product-page", name);

        click(By.linkText("Add to cart"));
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        assertEquals("Product added", alert.getText());
        alert.accept();
        assertNull(ExpectedConditions.alertIsPresent().apply(driver));
        screenshot("07c-product-after-alert-closed", name);
    }
}

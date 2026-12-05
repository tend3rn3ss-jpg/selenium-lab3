package lab;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.Color;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.net.URI;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ScheduleTest extends BrowserTest {
    private static final By SCHEDULE_LINK = By.cssSelector("a[title='Расписание'][href*='/raspisaniya/']");
    private static final By CLASSES_LINK = By.xpath(
            "//a[normalize-space(.)='Смотрите на сайте' and @href='https://rasp.dmami.ru/']");
    private static final By GROUP_INPUT = By.cssSelector("input.groups:not(.input-dpo)");
    private static final By GROUP_RESULTS = By.cssSelector(".found-groups .group");
    private static final By TODAY = By.cssSelector(".schedule-week .schedule-day_today");
    private static final By OTHER_DAY = By.cssSelector(".schedule-week .schedule-day:not(.schedule-day_today)");
    private static final List<String> WEEKDAYS = List.of(
            "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье");

    @Test
    void findsTheGroupAndChecksTodayHighlight() {
        String group = System.getProperty("group", "251-672");
        driver.get("https://mospolytech.ru/");
        click(SCHEDULE_LINK);
        wait.until(ExpectedConditions.urlContains("/raspisaniya/"));

        Set<String> oldTabs = driver.getWindowHandles();
        click(CLASSES_LINK);
        switchToNewTab(oldTabs);

        WebElement search = visible(GROUP_INPUT);
        assertEquals("rasp.dmami.ru", URI.create(driver.getCurrentUrl()).getHost());
        search.sendKeys(group);
        wait.until(ExpectedConditions.textToBePresentInElementLocated(GROUP_RESULTS, group));
        List<WebElement> results = driver.findElements(GROUP_RESULTS).stream()
                .filter(WebElement::isDisplayed)
                .toList();
        assertEquals(List.of(group), results.stream().map(WebElement::getText).toList());
        screenshot("06a-schedule-search", null);

        results.get(0).click();
        WebElement today = visible(TODAY);
        assertEquals(group, visible(GROUP_INPUT).getDomProperty("value"));
        String expectedDay = WEEKDAYS.get(LocalDate.now(ZoneId.of("Europe/Moscow"))
                .getDayOfWeek().getValue() - 1);
        assertEquals(expectedDay, today.findElement(By.cssSelector(".schedule-day__title")).getText());

        Color todayColor = Color.fromString(today.getCssValue("background-color"));
        Color otherColor = Color.fromString(visible(OTHER_DAY).getCssValue("background-color"));
        assertNotEquals(otherColor, todayColor, "The current day must have a different background");
        assertNotEquals(Color.fromString("rgba(0, 0, 0, 0)"), todayColor, "The highlight must be visible");
        screenshot("06b-schedule-today", today.findElement(By.cssSelector(".schedule-day__title")));
    }
}

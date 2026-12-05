package lab;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.Color;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.net.URL;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TodoTest extends BrowserTest {
    private static final By TASKS = By.cssSelector("li.todo-item");
    private static final By STATUS = By.cssSelector("header p");
    private static final By COMPLETE = By.cssSelector("header p span.text-green-500");
    private static final String COMPLETE_MESSAGE = "All tasks completed! Great work!";

    @Test
    void completesFiveTasksThenAddsAndCompletesSixth() {
        URL page = getClass().getResource("/sample-to-do-app.html");
        assertNotNull(page, "Place the original sample-to-do-app.html in src/test/resources");
        driver.get(page.toExternalForm());

        assertEquals("Sample To-Do App", visible(By.tagName("h1")).getText());
        List<WebElement> originalTasks = wait.until(
                ExpectedConditions.numberOfElementsToBe(TASKS, 5));
        assertEquals(remaining(5, 5), visible(STATUS).getText());
        screenshot("01a-todo-start", null);

        for (int index = 0; index < originalTasks.size(); index++) {
            WebElement task = originalTasks.get(index);
            assertTaskState(task, false);
            task.findElement(By.cssSelector("input[type=checkbox]")).click();
            assertTaskState(task, true);

            int tasksLeft = originalTasks.size() - index - 1;
            if (tasksLeft > 0) {
                assertEquals(remaining(tasksLeft, 5), visible(STATUS).getText());
            } else {
                assertGreenCompletion();
            }
        }
        screenshot("01b-todo-five-completed", null);

        String newTaskText = "Check Selenium results";
        visible(By.id("sampletodotext")).sendKeys(newTaskText);
        click(By.id("addbutton"));

        List<WebElement> sixTasks = wait.until(ExpectedConditions.numberOfElementsToBe(TASKS, 6));
        WebElement newTask = sixTasks.get(5);
        assertEquals(newTaskText, newTask.findElement(By.tagName("span")).getText());
        assertTaskState(newTask, false);
        assertEquals(remaining(1, 6), visible(STATUS).getText());
        screenshot("01c-todo-one-of-six", null);

        newTask.findElement(By.cssSelector("input[type=checkbox]")).click();
        assertTaskState(newTask, true);
        assertGreenCompletion();
        screenshot("01d-todo-six-completed", null);
    }

    private void assertTaskState(WebElement task, boolean completed) {
        WebElement checkbox = task.findElement(By.cssSelector("input[type=checkbox]"));
        WebElement text = task.findElement(By.tagName("span"));
        assertEquals(completed, checkbox.isSelected(), text.getText());
        assertEquals(completed, text.getCssValue("text-decoration-line").contains("line-through"),
                "Strikethrough for " + text.getText());
    }

    private void assertGreenCompletion() {
        assertEquals(COMPLETE_MESSAGE, visible(STATUS).getText());
        Color color = Color.fromString(visible(COMPLETE).getCssValue("color"));
        java.awt.Color rgb = color.getColor();
        assertTrue(rgb.getGreen() > rgb.getRed() && rgb.getGreen() > rgb.getBlue(),
                "The completion message must be green, actual color: " + color.asHex());
    }

    private String remaining(int open, int total) {
        return "You have %d of %d tasks remaining.".formatted(open, total);
    }
}

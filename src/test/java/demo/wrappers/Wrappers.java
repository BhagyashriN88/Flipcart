package demo.wrappers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;



public class Wrappers {

    private static WebDriverWait waitFor(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public static void openUrl(WebDriver driver, String url) {
        driver.get(url);
    }

    public static void click(WebDriver driver, By locator) {
        waitFor(driver).until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    public static void sendKeys(WebDriver driver, By locator, String text) {
        WebElement element = waitFor(driver).until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(text);
    }

    public static List<WebElement> findAll(WebDriver driver, By locator) {
        return waitFor(driver).until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

    public static void waitForUrlContains(WebDriver driver, String fragment) {
        waitFor(driver).until(ExpectedConditions.urlContains(fragment));
    }

    public static void closeLoginPopupIfPresent(WebDriver driver) {
        List<WebElement> close = driver.findElements(By.xpath("//button[contains(text(),'✕')]"));
        if (!close.isEmpty()) {
            close.get(0).click();
        }
    }

    public static void search(WebDriver driver, String text) {
    WebElement box = waitFor(driver).until(ExpectedConditions.visibilityOfElementLocated(By.name("q")));
    box.clear();
    box.sendKeys(text, Keys.ENTER);
}
}
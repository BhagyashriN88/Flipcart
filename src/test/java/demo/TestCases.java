package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;

import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;

    private static final By RATING = By.xpath("//span[starts-with(@id,'productRating')]");
    private static final By PRODUCT_LINK = By.xpath("//a[@title]");
    private static final By PRODUCT_TITLE = By.xpath("//div[contains(@class,'RG5Slk')]");
    private static final By DISCOUNT = By.xpath("//*[contains(text(),'% off')]");
    private static final By TITLE_BEFORE_DISCOUNT = By.xpath("preceding::div[contains(@class,'RG5Slk')][1]");
    private static final By CARD = By.xpath("//div[@class='RGLWAk']");
    private static final By CARD_TITLE = By.xpath(".//a[@title]");
    private static final By CARD_IMAGE = By.xpath(".//img[@alt]");
    private static final By CARD_REVIEWS = By.xpath(".//span[starts-with(normalize-space(text()),'(')]");

    @Test
    public void testCase01() {
        // testCase01: sort by popularity and count items rated 4 stars or lower
// (above the line: Wrappers.click(driver, By.xpath("//*[normalize-space(text())='Popularity']"));
        Wrappers.openUrl(driver, "https://www.flipkart.com");
        Wrappers.closeLoginPopupIfPresent(driver);
        Wrappers.search(driver, "Washing Machine");
        Wrappers.click(driver, By.xpath("//*[normalize-space(text())='Popularity']"));
        Wrappers.waitForUrlContains(driver, "sort=popularity");
        Wrappers.findAll(driver, PRODUCT_LINK);

       int count = 0;
for (int attempt = 0; attempt < 3; attempt++) {
    try {
        count = 0;
        for (WebElement rating : Wrappers.findAll(driver, RATING)) {
            String text = rating.getText().trim();
            if (!text.isEmpty() && Double.parseDouble(text) <= 4.0) {
                count++;
            }
        }
        break;
    } catch (StaleElementReferenceException e) {
        count = 0;
    }
}
System.out.println("Items with rating <= 4 stars: " + count);
    }

    @Test
    public void testCase02() {
        // testCase02: print title and discount for items discounted more than 17%
// (above: for (WebElement el : Wrappers.findAll(driver, DISCOUNT)) {)
        Wrappers.openUrl(driver, "https://www.flipkart.com");
        Wrappers.closeLoginPopupIfPresent(driver);
        Wrappers.search(driver, "iPhone");
        Wrappers.findAll(driver, PRODUCT_TITLE);

        for (WebElement el : Wrappers.findAll(driver, DISCOUNT)) {
            String text = el.getText().trim();
            if (!text.contains("% off")) {
                continue;
            }
            int discount = Integer.parseInt(text.replaceAll("[^0-9]", ""));
            if (discount > 17) {
                System.out.println(el.findElement(TITLE_BEFORE_DISCOUNT).getText() + " | " + discount + "% off");
            }
        }
    }

    @Test
    public void testCase03() {
        // testCase03: apply the 4 stars and above filter
// (above: Wrappers.click(driver, By.xpath("//div[contains(text(),'4★ & above')]"));)
        Wrappers.openUrl(driver, "https://www.flipkart.com");
        Wrappers.closeLoginPopupIfPresent(driver);
        Wrappers.search(driver, "Coffee Mug");
        Wrappers.click(driver, By.xpath("//div[contains(text(),'4★ & above')]"));
        Wrappers.waitForUrlContains(driver, "rating");

        List<String[]> items = new ArrayList<>(); // {title, imageUrl, reviews}
        for (int attempt = 0; attempt < 3 && items.isEmpty(); attempt++) {
            try {
                for (WebElement card : Wrappers.findAll(driver, CARD)) {
                    List<WebElement> reviewEl = card.findElements(CARD_REVIEWS);
                    if (reviewEl.isEmpty()) {
                        continue;
                    }
                    String digits = reviewEl.get(0).getText().replaceAll("[^0-9]", "");
                    if (digits.isEmpty()) {
                        continue;
                    }
                    items.add(new String[] {
                        card.findElement(CARD_TITLE).getAttribute("title"),
                        card.findElement(CARD_IMAGE).getAttribute("src"),
                        digits });
                }
            } catch (StaleElementReferenceException e) {
                items.clear();
            }
        }

        items.sort(Comparator.comparingInt((String[] i) -> Integer.parseInt(i[2])).reversed());
        for (int i = 0; i < Math.min(5, items.size()); i++) {
            System.out.println(items.get(i)[0] + " | " + items.get(i)[1]);
        }
    }

    /*
     * Do not change the provided methods unless necessary, they will help in automation and assessment
     */
    @BeforeTest
    public void startBrowser()
    {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log"); 

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
        // Sort by review count (highest first) and print the top 5
// (above: items.sort(...);)
    }

    @AfterTest
    public void endTest()
    {
        driver.close();
        driver.quit();

    }
}

package org.example.mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WikipediaSearchScreen {
    private static final By SEARCH_INPUT = AppiumBy.id("org.wikipedia:id/search_src_text");
    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public WikipediaSearchScreen(AndroidDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void searchFor(String query) {
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_INPUT));
        input.clear();
        input.sendKeys(query);
    }

    public boolean hasResult(String title) {
        return wait.until(d -> resultTitles().stream()
                .anyMatch(item -> title.equals(item.getText())));
    }

    public WikipediaArticleScreen openResult(String title) {
        WebElement result = wait.until(d -> resultTitles().stream()
                .filter(item -> title.equals(item.getText()))
                .findFirst()
                .orElse(null));
        result.click();
        return new WikipediaArticleScreen(driver, wait);
    }

    private List<WebElement> resultTitles() {
        WebElement results = driver.findElement(
                AppiumBy.id("org.wikipedia:id/fragment_search_results"));
        return results.findElements(By.className("android.widget.TextView"));
    }
}

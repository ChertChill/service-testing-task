package org.example.mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WikipediaArticleScreen {
    private static final By ARTICLE_VIEW = AppiumBy.id("org.wikipedia:id/page_web_view");
    private static final By MORE_OPTIONS = AppiumBy.accessibilityId("More options");
    private static final By SHARE = AppiumBy.id("org.wikipedia:id/page_share");
    private static final By SHARED_LINK = By.id("android:id/content_preview_text");
    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public WikipediaArticleScreen(AndroidDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public boolean isOpen() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ARTICLE_VIEW))
                .isDisplayed();
    }

    public String shareLink() {
        wait.until(ExpectedConditions.elementToBeClickable(MORE_OPTIONS)).click();
        wait.until(ExpectedConditions.elementToBeClickable(SHARE)).click();
        String link = wait.until(ExpectedConditions.visibilityOfElementLocated(SHARED_LINK))
                .getText();
        driver.navigate().back();
        return link;
    }

    public WikipediaSearchScreen goBackToResults() {
        driver.navigate().back();
        return new WikipediaSearchScreen(driver, wait);
    }
}

package org.example.mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WikipediaHomeScreen {
    private static final By SEARCH_TAB = AppiumBy.xpath(
            "//*[@resource-id='org.wikipedia:id/main_nav_tab_container']"
                    + "//android.widget.TextView[@text='Search']");
    private static final By SEARCH_CARD = AppiumBy.id("org.wikipedia:id/search_card");
    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public WikipediaHomeScreen(AndroidDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public boolean searchIsAvailable() {
        openSearchTab();
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_CARD)).isDisplayed();
    }

    public WikipediaSearchScreen openSearch() {
        openSearchTab();
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH_CARD)).click();
        return new WikipediaSearchScreen(driver, wait);
    }

    private void openSearchTab() {
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH_TAB)).click();
    }
}

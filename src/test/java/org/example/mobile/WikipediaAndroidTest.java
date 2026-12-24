package org.example.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.Map;
import org.example.mobile.pages.WikipediaArticleScreen;
import org.example.mobile.pages.WikipediaHomeScreen;
import org.example.mobile.pages.WikipediaSearchScreen;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class WikipediaAndroidTest {
    private AndroidDriver driver;
    private WebDriverWait wait;

    @BeforeClass(alwaysRun = true)
    public void createDriver() throws MalformedURLException {
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName(System.getProperty("device.name", "Android Emulator"))
                .setAppPackage("org.wikipedia")
                .setAppActivity("org.wikipedia.main.MainActivity")
                .setNoReset(true);
        String deviceId = System.getProperty("device.udid");
        if (deviceId != null && !deviceId.isBlank()) {
            options.setUdid(deviceId);
        }
        options.setCapability("appium:uiautomator2ServerLaunchTimeout", 60000);
        String serverUrl = System.getProperty("appium.url", "http://127.0.0.1:4723/");
        driver = new AndroidDriver(new URL(serverUrl), options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    @BeforeMethod(alwaysRun = true)
    public void returnToHome() {
        driver.executeScript("mobile: startActivity", Map.of(
                "component", "org.wikipedia/.main.MainActivity",
                "flags", "0x10008000",
                "stop", true,
                "wait", true));
        By navigation = By.id("org.wikipedia:id/main_nav_tab_container");
        for (int attempt = 0; attempt < 4 && driver.findElements(navigation).isEmpty(); attempt++) {
            driver.navigate().back();
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(navigation));
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(groups = "mobile")
    public void searchTabShowsSearchCard() {
        Assert.assertTrue(new WikipediaHomeScreen(driver, wait).searchIsAvailable());
    }

    @Test(groups = "mobile")
    public void searchShowsMatchingArticle() {
        WikipediaSearchScreen search = new WikipediaHomeScreen(driver, wait).openSearch();
        search.searchFor("Ada Lovelace");
        Assert.assertTrue(search.hasResult("Ada Lovelace"));
    }

    @Test(groups = "mobile")
    public void openedArticleHasExpectedShareLink() {
        WikipediaSearchScreen search = new WikipediaHomeScreen(driver, wait).openSearch();
        search.searchFor("Ada Lovelace");
        WikipediaArticleScreen article = search.openResult("Ada Lovelace");
        Assert.assertTrue(article.isOpen());
        Assert.assertTrue(article.shareLink()
                .startsWith("https://en.wikipedia.org/wiki/Ada_Lovelace"));
    }

    @Test(groups = "mobile")
    public void backFromArticleReturnsToResults() {
        WikipediaSearchScreen search = new WikipediaHomeScreen(driver, wait).openSearch();
        search.searchFor("Ada Lovelace");
        WikipediaArticleScreen article = search.openResult("Ada Lovelace");
        Assert.assertTrue(article.isOpen());
        Assert.assertTrue(article.goBackToResults().hasResult("Ada Lovelace"));
    }
}

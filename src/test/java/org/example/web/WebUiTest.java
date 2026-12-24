package org.example.web;

import java.time.Duration;
import org.example.web.pages.CheckboxesPage;
import org.example.web.pages.DropdownPage;
import org.example.web.pages.DynamicLoadingPage;
import org.example.web.pages.HomePage;
import org.example.web.pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class WebUiTest {
    private WebDriver driver;
    private WebDriverWait wait;
    private HomePage home;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        String browser = System.getProperty("browser", "chrome");
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        if ("chrome".equalsIgnoreCase(browser)) {
            ChromeOptions options = new ChromeOptions();
            if (headless) {
                options.addArguments("--headless=new");
            }
            driver = new ChromeDriver(options);
        } else if ("firefox".equalsIgnoreCase(browser)) {
            FirefoxOptions options = new FirefoxOptions();
            if (headless) {
                options.addArguments("-headless");
            }
            driver = new FirefoxDriver(options);
        } else {
            throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        home = new HomePage(driver, wait);
        home.open(System.getProperty("site.url", "https://the-internet.herokuapp.com/"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(groups = "web")
    public void navigationOpensLoginPage() {
        Assert.assertEquals(home.heading(), "Welcome to the-internet");
        home.openExample("Form Authentication");
        Assert.assertEquals(new LoginPage(driver, wait).heading(), "Login Page");
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/login"));
    }

    @Test(groups = "web")
    public void validLoginAndLogout() {
        home.openExample("Form Authentication");
        LoginPage login = new LoginPage(driver, wait);
        login.signIn("tomsmith", "SuperSecretPassword!");
        Assert.assertTrue(login.flashMessage().contains("You logged into a secure area!"));
        Assert.assertEquals(login.heading(), "Secure Area");
        login.signOut();
        Assert.assertEquals(login.heading(), "Login Page");
        Assert.assertTrue(login.flashMessage().contains("You logged out of the secure area!"));
    }

    @Test(groups = "web")
    public void invalidLoginShowsError() {
        home.openExample("Form Authentication");
        LoginPage login = new LoginPage(driver, wait);
        login.signIn("wrong-user", "wrong-password");
        Assert.assertTrue(login.flashMessage().contains("Your username is invalid!"));
        Assert.assertEquals(login.heading(), "Login Page");
    }

    @DataProvider
    public Object[][] options() {
        return new Object[][] {{"Option 1"}, {"Option 2"}};
    }

    @Test(groups = "web", dataProvider = "options")
    public void dropdownKeepsSelection(String option) {
        home.openExample("Dropdown");
        DropdownPage dropdown = new DropdownPage(driver);
        dropdown.select(option);
        Assert.assertEquals(dropdown.selectedOption(), option);
    }

    @Test(groups = "web")
    public void checkboxesCanBeChanged() {
        home.openExample("Checkboxes");
        CheckboxesPage checkboxes = new CheckboxesPage(driver);
        checkboxes.setChecked(1, true);
        checkboxes.setChecked(2, false);
        Assert.assertTrue(checkboxes.isChecked(1));
        Assert.assertFalse(checkboxes.isChecked(2));
    }

    @Test(groups = "web")
    public void dynamicContentAppearsAfterStart() {
        home.openExample("Dynamic Loading");
        DynamicLoadingPage loading = new DynamicLoadingPage(driver, wait);
        loading.openHiddenElementExample();
        Assert.assertEquals(loading.startAndReadResult(), "Hello World!");
    }
}

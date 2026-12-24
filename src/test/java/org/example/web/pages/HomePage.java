package org.example.web.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class HomePage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public HomePage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void open(String baseUrl) {
        driver.get(baseUrl);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#content h1")));
    }

    public String heading() {
        return driver.findElement(By.cssSelector("#content h1")).getText();
    }

    public void openExample(String name) {
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText(name))).click();
    }
}

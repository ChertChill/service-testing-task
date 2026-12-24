package org.example.web.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class DynamicLoadingPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public DynamicLoadingPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void openHiddenElementExample() {
        By exampleLink = By.linkText("Example 1: Element on page that is hidden");
        wait.until(ExpectedConditions.elementToBeClickable(exampleLink))
                .click();
    }

    public String startAndReadResult() {
        By startButton = By.cssSelector("#start button");
        By result = By.cssSelector("#finish h4");
        wait.until(ExpectedConditions.elementToBeClickable(startButton)).click();
        return wait.until(ExpectedConditions.visibilityOfElementLocated(result))
                .getText();
    }
}

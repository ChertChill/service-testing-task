package org.example.web.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public LoginPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public String heading() {
        By heading = By.cssSelector("#content h2");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(heading))
                .getText();
    }

    public void signIn(String username, String password) {
        driver.findElement(By.id("username")).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.cssSelector("#login button[type='submit']")).click();
    }

    public String flashMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("flash"))).getText();
    }

    public void signOut() {
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href='/logout']")))
                .click();
    }
}

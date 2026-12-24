package org.example.web.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class DropdownPage {
    private final WebDriver driver;

    public DropdownPage(WebDriver driver) {
        this.driver = driver;
    }

    public void select(String label) {
        new Select(driver.findElement(By.id("dropdown"))).selectByVisibleText(label);
    }

    public String selectedOption() {
        return new Select(driver.findElement(By.id("dropdown")))
                .getFirstSelectedOption().getText();
    }
}

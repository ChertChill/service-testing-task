package org.example.web.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class CheckboxesPage {
    private final WebDriver driver;

    public CheckboxesPage(WebDriver driver) {
        this.driver = driver;
    }

    private List<WebElement> boxes() {
        return driver.findElements(By.cssSelector("#checkboxes input[type='checkbox']"));
    }

    public boolean isChecked(int index) {
        return boxes().get(index - 1).isSelected();
    }

    public void setChecked(int index, boolean checked) {
        WebElement box = boxes().get(index - 1);
        if (box.isSelected() != checked) {
            box.click();
        }
    }
}

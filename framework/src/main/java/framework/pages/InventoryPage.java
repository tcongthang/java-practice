package framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/*
 * B2/B3: https://www.saucedemo.com/inventory.html (product list after login).
 * B2: isLoaded() / page title.  B3: sort dropdown, product names and prices.
 * TODO: extends BasePage.
 */
public class InventoryPage extends BasePage {
    private final By title = By.className("");
    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public String getTitle() {
    return getText(title);
    }


}

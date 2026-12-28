package ui;
import org.testng.Assert;
import org.testng.annotations.Test;

import base.BaseUiTest;
/*
 * UI-01 (B2): standard_user / secret_sauce logs in and lands on the product list.
 * UI-02/03 (B2): wrong password, locked_out_user -> error message (DataProvider).
 * TODO: extends BaseUiTest, @Test methods.
 */
import framework.pages.InventoryPage;
import framework.pages.LoginPage;

public class LoginTest extends BaseUiTest {

    @Test
    public void validUserCanLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginAs("standard_user", "secret_sauce");

        InventoryPage inventoryPage = new InventoryPage(driver);
        Assert.assertEquals(inventoryPage.getTitle(), "Swag Labs");
    }
}
package framework.pages;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/*
 * B2: https://www.saucedemo.com (login screen).
 * Locators (By) as private fields + one public method per user action, e.g. loginAs(user, password).
 * TODO (B2): extends BasePage.
 */

public class LoginPage extends BasePage {

    private final By username = By.id("user-name");
    private final By password = By.id("password");
    private final By loginButton = By.id("login-button");

    public LoginPage(WebDriver driver) {
        super(driver);          // gọi constructor của BasePage
    }

    public void loginAs(String username, String password) {
        // 3 dòng: inputText username, inputText password, click loginButton
        inputText(this.username, username);
        inputText(this.password, password);
        click(loginButton);
    }
}
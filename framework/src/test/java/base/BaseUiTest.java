package base;

import framework.config.ConfigReader;

import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/*
 * Parent of every UI test.
 * - Before each test: opens the default browser (alias "1") -> field "driver".
 * - A test can open more browsers by alias: getDriver("user2").
 * - After each test: quits EVERY browser in the map.
 */
public abstract class BaseUiTest extends BaseTest {

    protected WebDriver driver;                                   // default browser, used by most tests
    private final Map<String, WebDriver> drivers = new HashMap<>(); // alias -> browser

    @BeforeMethod
    public void openBrowser() {                                   // no parameters: TestNG calls it by itself
        driver = getDriver("1");
    }

    protected WebDriver getDriver(String alias) {
        if (!drivers.containsKey(alias)) {                        // only open a new Chrome if the alias is new
            ChromeOptions options = new ChromeOptions();
            if (ConfigReader.getBoolean("headless")) {
                options.addArguments("--headless=new");           // CI has no screen
            }
            WebDriver newDriver = new ChromeDriver(options);
            newDriver.manage().window().maximize();
            newDriver.get(ConfigReader.getString("uiBaseUrl"));
            drivers.put(alias, newDriver);
        }
        return drivers.get(alias);
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        for (WebDriver d : drivers.values()) {
            d.quit();                                             // quit = close all windows + end session
        }
        drivers.clear();                                          // next test starts with an empty map
    }
}

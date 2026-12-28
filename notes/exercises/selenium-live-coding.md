# Selenium in Java: live-coding guide

Goal: explain + live-code a **simple** Selenium test in Java (~15–20 min) and answer the usual interview questions.
Site: https://www.saucedemo.com (users `standard_user`, `locked_out_user`, password `secret_sauce`, public demo).

## 1. Java Selenium cheat sheet
| Java |
|---|
| `import org.openqa.selenium.WebDriver;` `import org.openqa.selenium.chrome.ChromeDriver;` |
| `WebDriver driver = new ChromeDriver();` |
| `driver.get(url);` |
| `driver.getTitle()` |
| `driver.getCurrentUrl()` |
| `driver.findElement(By.id("user-name"))` |
| `List<WebElement> els = driver.findElements(By.cssSelector(".x"));` |
| `el.sendKeys("abc");` |
| `el.click();` |
| `el.getText()` |
| `el.getAttribute("value")` (Selenium 4.x: also `getDomAttribute` / `getDomProperty`) |
| `el.isDisplayed()` |
| `new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.visibilityOfElementLocated(By.id("x")));` |
| `new Select(el).selectByVisibleText("Price (low to high)");` |
| `ChromeOptions o = new ChromeOptions(); o.addArguments("--headless=new");` |
| `driver.quit();` |
| `Assert.assertEquals(actual, expected);` (TestNG: actual first) |
| `@BeforeMethod` / `@AfterMethod(alwaysRun = true)` |
| `@DataProvider` |

Java traps: `;` at the end, types on every variable, `getX()` methods, `By.id(...)` is a method call, `==` on Strings compares references → use `.equals()`.

## 2. Live-coding ladder (build in this order, each level runs green)
| Level | What | Time |
|---|---|---|
| L1 | One `@Test`: new ChromeDriver → get → assert title "Swag Labs" → quit | 3 min |
| L2 | Login: find username/password/button by id, type, click, assert URL contains `inventory.html` | 4 min |
| L3 | Move driver create/quit to `@BeforeMethod` / `@AfterMethod(alwaysRun = true)` | 3 min |
| L4 | Explicit wait (`WebDriverWait`) for the product list instead of hoping it loaded | 3 min |
| L5 | Page Object: `LoginPage` with locators + `loginAs(user, pass)`; test reads like a sentence | 5 min |
| L6 (if time) | Negative login with `@DataProvider` → error message text | 4 min |
In an interview say out loud what you do at each level: "first make it work, then remove duplication, then make it stable".

## 3. Interview questions (short answers)
1. **findElement vs findElements?** One element, throws `NoSuchElementException` if none / a `List`, empty if none (no exception).
2. **Implicit vs explicit vs Thread.sleep?** Implicit: global wait for every find. Explicit: wait for one condition (visible, clickable). Sleep: fixed time, slow and flaky. Use explicit; don't mix implicit + explicit.
3. **Locator priority?** id → name → CSS → XPath. Prefer stable test ids (`data-test`). Avoid absolute XPath.
4. **CSS vs XPath?** CSS faster/shorter; XPath can go to parent and match text (`//button[text()='Login']`).
5. **close() vs quit()?** close = current window; quit = all windows + ends the driver session.
6. **Common exceptions?** NoSuchElement, StaleElementReference (DOM re-rendered → find again), ElementClickIntercepted (something on top), Timeout (explicit wait gave up).
7. **What is POM, why?** One class per page: locators + actions. Locator changes in one place; tests readable.
8. **Selenium 4 vs 3?** W3C protocol, Selenium Manager downloads drivers, relative locators, CDP/BiDi, new window/tab API.
9. **How do you run headless / in CI?** `ChromeOptions --headless=new`, from config or `-Dheadless=true`.
10. **How to run in parallel safely?** One driver per thread: `ThreadLocal<WebDriver>`; quit + remove after each test.
11. **Handle dropdown / alert / iframe / new tab?** `Select`; `driver.switchTo().alert()`; `switchTo().frame(...)`; `switchTo().window(handle)`.
12. **Screenshot on failure?** `((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES)` in a TestNG listener `onTestFailure`.
13. **Flaky test, what do you do?** Find the cause (timing, data, order), replace sleeps with explicit waits, independent test data, retry only as last resort.

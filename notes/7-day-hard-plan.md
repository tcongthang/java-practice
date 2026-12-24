# 7-Day Hard Plan: Build a Test Framework, Learn Java Along the Way

**Budget:** 7 days × 7 h (+1 h quiz in the evening).
**Schedule:** 08:30–12:00 block A · 13:30–17:00 block B · 20:00–21:00 quiz.
**Stack:** Java 22 · Maven 3.9 · TestNG 7 · RestAssured 5 · Selenium 4 · Jackson.
**Targets:** API https://restful-booker.herokuapp.com · UI https://www.saucedemo.com

> 📚 **Learning order = `notes/exercises/COURSE.md`** (basic → advanced, one new thing per lesson, each lesson with a full guide: purpose → manual → API → design → code → prove → improve). The test-case tables below are the *content*; COURSE.md is the *order*.

## Rules
1. No next block until the code compiles and the tests run.
2. Stuck for more than 20 minutes → ask.
3. Quiz every evening, **pass = 8/10**; otherwise redo the weak block the next morning.
4. `git push` every day.
5. You write the code; AI gives hints, templates and reviews.

---

## Framework layout (target)
```
framework/
├── pom.xml · testng.xml (suites: api, ui, unit, all)
└── src/
    ├── main/java/framework/
    │   ├── config/      ConfigReader (static, private ctor), Environment (enum)
    │   ├── exceptions/  ConfigException (checked), FrameworkException (unchecked)
    │   ├── models/      Booking (+ static nested Builder), BookingDates, Product (Comparable)
    │   ├── api/         ApiClient (interface), AuthClient, BookingClient
    │   ├── ui/          Browser (enum), DriverFactory, pages/BasePage (abstract), LoginPage, InventoryPage, CartPage, CheckoutPage
    │   └── utils/       PriceParser, ReportBuilder, ScreenshotUtils
    ├── main/resources/  config.properties
    └── test/java/
        ├── base/        BaseTest (abstract), BaseApiTest, BaseUiTest (protected driver)
        ├── listeners/   ScreenshotListener (ITestListener)
        ├── api/  ui/  unit/
```

---

## Test cases

### API: Restful Booker
> ⚠️ It's a shared public API: other people delete or reset data at any time. **Every test creates its own data.** Never depend on existing IDs.

| ID | Test case | Expected (verified live) | Java learned |
|---|---|---|---|
| API-01 | Health check `GET /ping` | 201 | TestNG `@Test`, `assertEquals` |
| API-02 | Auth with valid credentials | 200, `token` not blank | `String.isBlank`, `JsonPath` |
| API-03 | Auth with wrong password | **200** + `reason = "Bad credentials"` (no 401!) | negative testing, assert the body, not just the status |
| API-04 | Create booking | 200, response `booking` **equals** the request POJO | POJO, **static nested Builder**, **equals/hashCode**, `toString`, Jackson |
| API-05 | Get booking by id | 200, fields match | `jsonPath.get()` returns `Object` → **downcast**, **autoboxing** `Integer` |
| API-06 | Get non-existing id | 404 | — |
| API-07 | Filter `?firstname=&lastname=` | list contains the created id | `List<Integer>.contains` (uses `Integer.equals`), **Stream** `anyMatch` |
| API-08 | Update (PUT) with `Cookie: token=` | 200, `totalprice` updated | **HashMap** headers |
| API-09 | Update without token | 403 | — |
| API-10 | Partial update (PATCH) firstname | only firstname changes | compare POJOs except one field |
| API-11 | Delete with Basic auth, then GET | **201**, then 404 | chained requests |
| API-12 | Create with missing fields | **500** (API bug: should be 400) → write it down as a known bug | `expectedExceptions` / soft assert |
| API-13 | Data-driven create (5 sets: deposit false, price 0, unicode name "Nguyễn", long name, add-ons null) | 200 for all | **`@DataProvider` → `Object[][]`**, primitives `int`/`boolean` |
| API-14 | Response time | < 3000 ms | **`long`**, `System.currentTimeMillis` |
| API-15 | Cleanup: every created id is queued, deleted in `@AfterClass` | queue empty at the end | **`Queue`/`ArrayDeque`**, `offer`/`poll`, **`while`** |
| API-16 | Checkout date before checkin | document the actual behavior (likely accepted = bug) | thinking like a tester |

### UI: Sauce Demo (password for all users: `secret_sauce`)
| ID | Test case | Expected | Java learned |
|---|---|---|---|
| UI-01 | Login `standard_user` | title "Products", 6 items | Page Object, **encapsulation** (private locators) |
| UI-02 | Login `locked_out_user` | "Epic sadface: Sorry, this user has been locked out." | String asserts |
| UI-03 | Wrong password | "Epic sadface: Username and password do not match any user in this service" | — |
| UI-04 | Empty username / empty password (data-driven) | "...Username is required" / "...Password is required" | **HashMap** case → message, `@DataProvider` |
| UI-05 | Open `/inventory.html` without logging in | error "You can only access '/inventory.html' when you are logged in." | — |
| UI-06 | Sort Name (A to Z) | matches the natural order | **`Product implements Comparable`** |
| UI-07 | Sort Name (Z to A) | reversed | `Comparator.reverseOrder()`, anonymous class vs lambda |
| UI-08 | Sort Price low→high / high→low | matches | `Comparator.comparingDouble`, **parse `"$29.99"` → `double`**, `charAt(0)` is a **`char`**, **Stream** `map(...).toList()` |
| UI-09 | Product names are unique and sorted | `TreeSet` size == list size | **`SortedSet`/`TreeSet`** |
| UI-10 | Add 3 items | cart badge "3" | `Integer.parseInt` (String → int) |
| UI-11 | Remove 1 item from the cart | badge "2" | **`Iterator.remove`** over the cart items |
| UI-12 | Checkout with an empty field (first / last / zip) | "Error: First Name is required" ... | **`switch`** on the missing field |
| UI-13 | Checkout overview totals | item total = sum (**Stream** `mapToDouble().sum()`), total = item total + tax | **never `==` on `double`** → `assertEquals(a, b, 0.01)`; `float` vs `double` precision |
| UI-14 | Finish the order | "Thank you for your order!" | — |
| UI-15 | Logout | back on the login page | — |
| UI-16 | `problem_user`: all product images identical (known bug) | expected FAIL → screenshot saved | **`(TakesScreenshot)` downcast**, listener |
| UI-17 | `performance_glitch_user` login | page loads within the timeout | explicit wait, **`do-while`** retry, catch `TimeoutException` (unchecked) |
| UI-18 | Reset App State clears the cart | badge gone | `(JavascriptExecutor)` downcast |
| UI-19 | Products under $20: count and names, cheapest, most expensive | matches the page | **Stream** `filter`, `count`, `min`/`max` → `Optional`, `Collectors.joining` |

### Unit tests: framework code
| ID | Test case | Java learned |
|---|---|---|
| UT-01 | `ConfigReader` reads values; missing file → `ConfigException` | **checked** exception, try-with-resources, **`FileInputStream` + `BufferedInputStream`** |
| UT-02 | `PriceParser("$29.99")` = 29.99; `"abc"` → `IllegalArgumentException` | **unchecked** exception, `assertThrows` |
| UT-03 | `Booking` equals/hashCode contract: `HashSet` size 1 | **hashCode/equals** |
| UT-04 | `ReportBuilder` output format | **`StringBuilder` vs `StringBuffer`** |
| UT-05 | `BasePage` keeps the last 10 actions | **`LinkedList`** (`addLast`/`removeFirst`) vs `ArrayList` |
| UT-06 | Normalize product names in place | **`ListIterator.set`** |
| UT-08 | `ReportBuilder` summary: count by status (PASS/FAIL/SKIP) and average duration | **Stream** `groupingBy` + `counting`, `averagingLong` |
| UT-07 | Debug exercise: a planted bug in the sort or price code | **debugger**: breakpoint, step, watch |

---

## Coverage: the 26 required topics
| # | Topic | Where |
|---|---|---|
| 1 | OOP | the whole framework: BaseTest, BasePage, Page Objects, clients |
| 2 | 8 primitives | `int` price, `boolean` deposit, `long` time, `double` price, `char` '$', `float` tax (UI-13), `byte` retries, `short` timeout (config) |
| 3 | Casting | downcast `(TakesScreenshot)`, `(JavascriptExecutor)`, `jsonPath` Object; upcast `WebDriver d = new ChromeDriver()`; boxing in `Queue<Integer>`; widening/narrowing in price math |
| 4 | Control flow | `switch` (Browser, UI-12), `do-while` (UI-17), `while` (API-15), for-each |
| 5 | Arrays | `Object[][]` DataProvider, `Arrays.sort` + `Arrays.copyOf` on prices (UI-08) |
| 6 | Class, inner class | `Booking.Builder` (static nested), anonymous `Comparator` (UI-07) |
| 7 | Interface, abstract | `ApiClient`, `ITestListener`, `BaseTest`, `BasePage` |
| 8 | static/private/public/protected | `ConfigReader`, `DriverFactory`, locators, `protected driver` |
| 9 | hashCode/equals | API-04, UT-03 |
| 10 | Iterator, ListIterator | UI-11, UT-06 |
| 11 | ArrayList, LinkedList | product lists, UT-05 |
| 12 | SortedSet | UI-09 |
| 13 | HashMap | API-08 headers, UI-04 |
| 14 | Queue | API-15 |
| 15 | Comparable, Comparator | UI-06 to UI-08 |
| 16–22 | I/O (**reduced**) | read: `FileInputStream` + `BufferedInputStream` (UT-01) · write: `FileOutputStream` + `BufferedOutputStream` (screenshot, UI-16) · `InputStream`/`OutputStream` as parameter types · Serialization: *optional* (save the auth token, `transient`) |
| 23 | String API | price parsing, error messages, UT-04 |
| 24 | Exceptions | UT-01 (checked), UT-02 (unchecked), UI-17 (`TimeoutException`), `finally driver.quit()` |
| 25 | Unit test | UT-01 to UT-06 (TestNG asserts; JUnit 5 differences explained) |
| 26 | Debug | UT-07 |
| + | Stream API | API-07, UI-08, UI-13, UI-19, UT-08 |
| + | REST API | API-01 to API-16 (methods, status codes, headers, auth, JSON, query params) |
| + | Test setup / teardown | `@BeforeSuite` (config), `@BeforeMethod` (new driver), `@AfterMethod` (screenshot + `driver.quit()` in `finally`), `@AfterClass` (API cleanup) |

---

## Topic tracker: applied in the framework only
> Rule: theory learned outside the framework (GSM/HR exercises, Q&A) does **not** count. A topic is ✅ only when every sub-item runs in framework code with a green test.
> ✅ done · 🟡 partly applied · ⬜ not yet

| # | Topic | Status | Applied so far (file) | Still to apply |
|---|---|---|---|---|
| 1 | OOP | 🟡 | inheritance `SmokeTest extends BaseTest`; encapsulation `private static props` (`ConfigReader`) | polymorphism (`WebDriver d = new ChromeDriver()`, `ApiClient`), Page Objects |
| 2 | 8 primitives | 🟡 | `int` (`getInt`), `boolean` (`getBoolean`), `double` (`PriceParse`) | `long`, `char`, `float`, `byte`, `short` |
| 3 | Casting | ⬜ | – | widening/narrowing, autoboxing/unboxing, upcast/downcast (`TakesScreenshot`, `jsonPath` Object) |
| 4 | Control flow | 🟡 | `if` (`ConfigReader.getString`) | `switch`, `while`, `do-while`, for-each |
| 5 | Arrays | ⬜ | – | `Object[][]` DataProvider, `Arrays.sort`/`copyOf`, multi-dimensional |
| 6 | Class, inner class, method | 🟡 | classes + static methods (`ConfigReader`) | static nested `Booking.Builder`, anonymous `Comparator` |
| 7 | Interface, abstract class | 🟡 | `abstract BaseTest` | `ApiClient` interface, `ITestListener`, `abstract BasePage` |
| 8 | static/private/public/protected | 🟡 | `static`, `private` ctor, `public` (`ConfigReader`, `BaseTest`) | `protected driver` (`BaseUiTest`) |
| 9 | hashCode/equals | ⬜ | – | `Booking` (API-04, UT-03) |
| 10 | Iterator, ListIterator | ⬜ | – | UI-11, UT-06 |
| 11 | ArrayList, LinkedList | ⬜ | – | product lists, UT-05 history |
| 12 | SortedSet | ⬜ | – | UI-09 |
| 13 | HashMap | ⬜ | – | API-08 headers, UI-04 |
| 14 | Queue | ⬜ | – | API-15 cleanup |
| 15 | Comparable, Comparator | ⬜ | – | UI-06..08 |
| 16–22 | I/O | 🟡 | `InputStream`, `FileInputStream` + `BufferedInputStream`, try-with-resources (`ConfigReader.load`) | `FileOutputStream` + `BufferedOutputStream` (screenshot), Serialization optional |
| 23 | String, StringBuilder, StringBuffer, toString | 🟡 | `trim`, `replace`, `isBlank`, immutability (`PriceParse`) | `StringBuilder`/`StringBuffer` (`ReportBuilder`, UT-04), `Booking.toString` |
| 24 | Checked/unchecked exceptions | 🟡 | checked `ConfigException` + `throws` chain; unchecked `IllegalArgumentException` (`getString`), wrap `NumberFormatException` with cause (`PriceParse`) | `FrameworkException`, `TimeoutException`, `finally driver.quit()` |
| 25 | Unit test | 🟡 | UT-01 `ConfigReaderTest`, UT-02 `PriceParserTest` (`assertEquals` with delta, `assertThrows`) | UT-03..UT-08 |
| 26 | Debug | ⬜ | – | UT-07 planted bug: breakpoint, step, watch |
| + | Stream API | ⬜ | – | API-07, UI-08, UI-13, UI-19, UT-08 |
| + | REST API | 🟡 | API-01 `HealthCheckTest` (GET, status code), `BaseApiTest` baseURI, Allure request/response attachments | API-02..16: POST/PUT/PATCH/DELETE, JSON body, headers, auth, query params |
| + | Setup / teardown | 🟡 | `@BeforeSuite` (`BaseTest`), `@BeforeClass` (`ConfigReaderTest`, `BaseApiTest`), lifecycle demo | `@BeforeMethod`/`@AfterMethod` driver, `@AfterClass` API cleanup |

**Score (2026-12-24, Day 2 started):** ✅ 0 / 🟡 13 / ⬜ 16 of 29 · test cases 3 / 43 (UT-01, UT-02, API-01) · suite 13/13 green · Allure report added.

---

> 📌 Full map of every prepared interview question → framework code (and jitsi patterns to study): `notes/interview-to-framework-map.md`.

## Interview extras: automation framework topics not yet in the test cases
> Goal: interviews for **automation framework building** (Java core + REST API + TestNG + Selenium). These are the usual questions the 43 test cases don't cover yet; each one is attached to a day so it gets built, not just read.

| Area | Topic | Build it in | Day |
|---|---|---|---|
| TestNG | `groups` (smoke/regression) + run with `-Dgroups=smoke` | tag API-01, UI-01 as smoke | 2 |
| TestNG | `@DataProvider` | API-13, UI-04 (already planned) | 3, 4 |
| TestNG | `SoftAssert` vs hard assert | API-05 field checks | 2 |
| TestNG | `dependsOnMethods`, `priority`, `enabled=false` (and why to avoid test dependencies) | one demo in `LifeCycleTest` | 3 |
| TestNG | `IRetryAnalyzer` (retry flaky tests) | UI-17 performance_glitch_user | 6 |
| TestNG | listeners `ITestListener` | `ScreenshotListener` (already planned) | 6 |
| TestNG | parallel run (`parallel="classes"`, `thread-count`) + `ThreadLocal<WebDriver>` | `DriverFactory` | 6 |
| REST | methods + idempotency (GET/PUT/DELETE idempotent, POST not), status code families 2xx/4xx/5xx | API-04..11 | 2–3 |
| REST | serialization/deserialization (POJO ↔ JSON with Jackson) | `Booking` (API-04) | 2 |
| REST | `RequestSpecification` instead of static globals | `BaseApiTest` refactor | 3 |
| REST | JSON schema validation | API-05 (`json-schema-validator`) | 3 |
| REST | auth types: token cookie, Basic, (Bearer explained) | API-08, API-11 | 3 |
| Selenium | locator strategies (id, css, xpath) and which to prefer | `LoginPage` | 4 |
| Selenium | implicit vs explicit vs fluent wait; `NoSuchElement`, `StaleElementReference`, `TimeoutException` | `BasePage` | 4 |
| Selenium | Page Object Model vs PageFactory (`@FindBy`) | `LoginPage` (POM), explain PageFactory | 4 |
| Selenium | `Actions`, dropdown `Select` | sort dropdown UI-06..08 | 5 |
| Selenium | alerts, frames, windows/tabs | explain + one demo page (the-internet.herokuapp.com) | 6 |
| Selenium | headless, Selenium Grid / remote driver | `DriverFactory` (`headless` from config) | 4 |
| Java core | `enum` with fields + `switch` on it | `Browser` enum in `DriverFactory` | 4 |
| Java core | `final` (variable, method, class) vs `finally` | constants, `final class ConfigReader`, `finally driver.quit()` | 4 |
| Java core | constructors, `this(...)` / `super(...)` chaining, overloading | `BasePage(WebDriver)` → `LoginPage` | 4 |
| Java core | generics `<T>` (generic method / class) | `ApiClient.get(path, Class<T> type)` returns a POJO | 2 |
| Java core | `Optional` instead of `null` | UI-19 cheapest product, `findBookingId` | 2, 5 |
| Java core | functional interfaces + lambdas (`Predicate`, `Function`, `Supplier`) | custom wait condition in `BasePage` | 4 |
| Java core | `String` pool, `==` vs `equals` on Strings, immutability | UI-02/03 message asserts | 4 |
| Java core | varargs (`String... values`) | `assertAllVisible(By... locators)` | 5 |
| Java core | `ThreadLocal`, basic thread safety | parallel `DriverFactory` | 6 |
| Framework | layers (config, clients, pages, tests, utils, reporting), why each exists | README diagram | 7 |
| Framework | reporting (Allure ✅), logging (SLF4J), CI (GitHub Actions running `mvn test`) | Allure done · CI on day 7 | 7 |
| Framework | how to handle flaky tests, test data, environments (`-Denv=`) | discussion + config | 7 |

---

## Schedule
| Day | Block A (08:30–12:00) | Block B (13:30–17:00) | Done when |
|---|---|---|---|
| **1** | Maven project, `pom.xml`, TestNG annotations + setup/teardown order, `testng.xml` suites | `ConfigReader` + exceptions, `abstract BaseTest` · **UT-01, UT-02** | `mvn test` green, 2 unit tests pass |
| **2** | POJOs + Builder + equals/hashCode, `ApiClient`/`BookingClient` · **API-01, 02, 03, UT-03** | **API-04, 05, 06, 07, 14** | 9 tests green |
| **3** | Auth token, HashMap headers · **API-08, 09, 10, 11** | Queue cleanup, DataProvider · **API-12, 13, 15, 16** | all 16 API tests (API-12 marked as a known bug) |
| **4** | `Browser` enum, `DriverFactory`, `BasePage` + LinkedList history · **UI-01, UT-05** | `LoginPage` · **UI-02, 03, 04, 05** | 5 login tests green |
| **5** | `Product` (Comparable), `InventoryPage`, `PriceParser` · **UI-06, 07, 08, 09, 19** | Cart + Iterator · **UI-10, 11, 15, 18, UT-06** | sorting + cart green |
| **6** | `CheckoutPage` · **UI-12, 13, 14** | `ScreenshotListener` (Buffered output), `ReportBuilder` · **UI-16, 17, UT-04, UT-08, UT-07 (debug)** | forced failure → PNG saved; bug found |
| **7** | Read jitsi-meet-torture (`AbstractBaseTest`, `ParticipantType`, `FailureListener`, `TestSettings`) and compare; README; full run | Review `notes/`; **mock interview** | repo presentable, interview ≥ 80% |

## Progress
- [x] Day 1 · quiz __/10 (pending) · tests 12/12 green
- [ ] Day 2 · quiz __/10 · tests __
- [ ] Day 3 · quiz __/10 · tests __
- [ ] Day 4 · quiz __/10 · tests __
- [ ] Day 5 · quiz __/10 · tests __
- [ ] Day 6 · quiz __/10 · tests __
- [ ] Day 7 · mock interview __%

## Cut list (if behind schedule)
Drop in this order: Serialization → API-16 → UI-18 → UI-17 → UT-06 → API-10 → UI-05.
**Never drop:** equals/hashCode (API-04), Comparable/Comparator (UI-06..08), exceptions (UT-01/02), config read + screenshot write (I/O), TestNG basics, CRUD (API-04..11), Page Objects, the screenshot listener.

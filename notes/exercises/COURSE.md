# Course: 7 days, 7 modules, one module per day (v2, after 3 reviews)

**Rules**
- Every lesson = **one real test case** done like at work: purpose → test case spec → manual run → understand the API/page → design → automate from hints → prove it can fail (+ debug it) → refactor. Format: `_TEMPLATE.md`.
- **One new thing per lesson.** Make it work first (simple loop / raw JSON), refactor after (stream / POJO / client).
- **Unit tests only for framework utilities** (ConfigReader, PriceParse, report builder).
- Each test **creates its own data** (Restful Booker is a shared public server, ids change).

**Daily time budget (6–8 h)**
| Block | Time |
|---|---|
| Morning quiz on yesterday (direct Q&A) | 30 min |
| 5–6 lessons × 50–70 min | 5–5.5 h |
| Evening: Q&A notes + review questions with answers | 30 min |
| Buffer (errors, re-do, questions) | 1 h |

Products: API **Restful Booker** https://restful-booker.herokuapp.com (docs: /apidoc/index.html) · UI **Sauce Demo** https://www.saucedemo.com · extra UI pages https://the-internet.herokuapp.com (alerts, frames, windows).

---

## Day 1 · Module 1: Project setup ✅
| # | Lesson | Java / tool | Status |
|---|---|---|---|
| 1.1 | Maven project, `pom.xml` | dependencies, lifecycle | ✅ |
| 1.2 | TestNG lifecycle, xml suites, `-D` | annotations | ✅ |
| 1.3 | `ConfigReader` + UT-01 | **FileInputStream, BufferedInputStream, InputStream**, try-with-resources, **checked exception, static, private, int, boolean** | ✅ |
| 1.4 | `BaseTest`, `BaseApiTest`, Allure | **inheritance, abstract**, `throws` chain | ✅ |
| 1.5 | `PriceParse` + UT-02 | **String, unchecked exception, double** | ✅ |

## Day 2 · Module 2: API test cases, basic CRUD (raw RestAssured)
| # | Test case | Request | New thing | Status |
|---|---|---|---|---|
| 2.0 | Project structure clean-up (15 min) | — | packages: `framework.api` (API tests), `framework.ui` (Day 5), `framework.unit` (utility tests only), `framework.base` (base classes); fix xml class names; rule: `src/main` = framework code with no test library (config, models, utils, later clients, pages, driver); `src/test` = anything using TestNG (base classes, tests, listeners). jitsi-meet-torture puts everything in `src/test` (0 files in main), which is also valid. | ⬜ **start here** |
| 2.1 | API-01 Health check → 201 | `GET /ping` | given/when/then | ✅ |
| 2.2 | API-17 Get all booking ids → JSON list | `GET /booking` | keep a `Response`; status, header, body, time (**long**); `List<Integer>` from jsonPath; for-each check | ⬜ · `L2.2-API-17-get-all-booking-ids.md` |
| 2.3 | API-04 Create booking → saved data | `POST /booking` | JSON body as String, `Content-Type`, extract id · `API-04-create-booking.md` | ⬜ |
| 2.4 | API-05 Get the booking you created + API-06 unknown id → 404 | `GET /booking/{id}` | path param, nested jsonPath (`bookingdates.checkin`), **first breakpoint** in the debugger | ⬜ |
| 2.5 | API-07 Search by name finds your booking | `GET /booking?firstname=&lastname=` | query params; for-each + `if` first, then refactor to **Stream anyMatch** | ⬜ |
| 2.6 | API-02 / 03 Login token / wrong password (200 + "Bad credentials") | `POST /auth` | token; negative test that returns 200 | ⬜ |
| 2.7 | API-08 / 09 Update with / without token → 200 / 403 | `PUT /booking/{id}` | **HashMap** headers, cookie | ⬜ |

## Day 3 · Module 3: API framework design (JSON → objects → client layer)
| # | Test case / refactor | Java core / tool | Status |
|---|---|---|---|
| 3.1 | API-10 / 11 Partial update, delete (body built from a Map, not a String) | **HashMap**, nested Map, **autoboxing**, Basic auth | ⬜ |
| 3.2 | `Booking` / `BookingDates` POJO + Builder; create sends a POJO | **class, private final fields, constructors (overloading), getters, composition, static nested Builder**, immutability; compare with `record` | ⬜ |
| 3.3 | API-05 read as object `response.as(Booking.class)` and compare in one assert; SoftAssert | Jackson deserialization, `@JsonIgnoreProperties`, **== vs equals, hashCode, toString, @Override**, HashMap internals Q&A | ⬜ |
| 3.4 | `BookingClient` with its own `RequestSpecification` / `ResponseSpecification`; remove global `RestAssured.baseURI`; logging (slf4j) | **has-a**, why static global state breaks in parallel | ⬜ |
| 3.5 | `ApiClient` interface + `AuthClient`; generic `<T> T get(path, Class<T>)` | **interface, polymorphism, generics, method overloading** | ⬜ |
| 3.6 | API-05b JSON schema validation | `json-schema-validator`, `matchesJsonSchemaInClasspath` | ⬜ |

## Day 4 · Module 4: API data, suite control, CI
| # | Test case / feature | Java core / tool | Status |
|---|---|---|---|
| 4.1 | Config per environment: `-Denv=qa` → `config-qa.properties`, loaded from classpath | `getResourceAsStream` (**InputStream**), secrets from env vars | ⬜ |
| 4.2 | API-13 Create 5 bookings with different data | `@DataProvider`, **Object[][] (2D array)**, `BookingFactory` test data | ⬜ |
| 4.3 | API-15 Clean up everything the tests created, even after a crash | **Queue / ArrayDeque, while**, `@AfterClass`; **Serialization** of the id list to a file (ObjectOutputStream / ObjectInputStream, Serializable, transient, **FileOutputStream, OutputStream**) | ⬜ |
| 4.4 | Suite control: groups smoke/regression, `priority`, `enabled`, `dependsOnMethods` chain vs independent tests, `@Parameters` / `@Optional` from xml | TestNG | ⬜ |
| 4.5 | API-14 response time, API-12 / 16 known bugs (how to report + keep a test for it) | **long**, `ResponseSpecification` time check | ⬜ |
| 4.6 | CI: GitHub Actions runs `mvn test` on every push | YAML, Maven in CI | ⬜ |

## Day 5 · Module 5: UI base (Selenium + Page Objects)
| # | Test case / framework part | Java core | Status |
|---|---|---|---|
| 5.1 | `Browser` enum + `DriverManager` with `ThreadLocal<WebDriver>` + `BaseUiTest`; browser from xml `@Parameters`; headless from config | **enum, switch, protected, final, upcasting** `WebDriver d = new ChromeDriver()`, custom unchecked `FrameworkException`, **try/finally** | ⬜ |
| 5.2 | UI-01 Standard user logs in, sees 6 products | locators id / css / xpath | ⬜ |
| 5.3 | `BasePage` (explicit-wait wrappers `click`, `type`, `waitVisible`) + `LoginPage`; PageFactory version side by side | **abstract class, super(...), encapsulation**; no `Thread.sleep`, no implicit wait | ⬜ |
| 5.4 | UI-02 / 03 / 04 Locked user, wrong password, empty fields (data-driven) | `@DataProvider` + **HashMap** case → message, **String equals vs ==** | ⬜ |
| 5.5 | UI-05 Inventory without login is refused | `TimeoutException`, FluentWait `ignoring(...)`, **lambda** wait condition | ⬜ |
| 5.6 | `BasePage` keeps the last 10 actions; print newest first on failure | **LinkedList** addLast/removeFirst vs **ArrayList**, **ListIterator** `hasPrevious()` | ⬜ |

## Day 6 · Module 6: UI collections + shopping flows
| # | Test case | Java core | Status |
|---|---|---|---|
| 6.1 | UI-06 Sort A→Z | `Select` class, **Product implements Comparable**, **ArrayList**, for-each | ⬜ |
| 6.2 | UI-07 / 08 Sort Z→A, price low→high / high→low | **Comparator** (anonymous class → lambda), **char** `charAt`, **double[] + Arrays.sort / copyOf**, Stream `map` + `PriceParse` | ⬜ |
| 6.3 | UI-09 names unique + sorted; UI-19 products under $20 | **SortedSet / TreeSet**, Stream `filter / count / min / max`, **Optional** | ⬜ |
| 6.4 | UI-10 / 11 Add 3 items, remove 1 | **Integer.parseInt**, **Iterator.remove**, ConcurrentModificationException | ⬜ |
| 6.5 | UI-12 Checkout with an empty field; UI-13 totals = items + tax | **switch**, **float vs double, widening / narrowing**, delta | ⬜ |
| 6.6 | UI-14 Finish order, UI-15 logout, UI-18 reset state | **downcasting** `(JavascriptExecutor) driver`, Actions hover | ⬜ |

## Day 7 · Module 7: Framework features + interview
| # | Feature | Java core | Status |
|---|---|---|---|
| 7.1 | UI-16 Screenshot + last actions on failure (listener) | **ITestListener**, downcast `TakesScreenshot`, **byte[]**, **FileOutputStream + BufferedOutputStream** | ⬜ |
| 7.2 | UI-17 Slow user: retry flaky tests | `IRetryAnalyzer`, **do-while** | ⬜ |
| 7.3 | Parallel run (`parallel="methods"`, thread-count) — works because of 3.4 + 5.1 | ThreadLocal | ⬜ |
| 7.4 | Summary report + UT-04 written in **JUnit 5** (compare with TestNG) | **StringBuilder vs StringBuffer**, Stream `groupingBy` | ⬜ |
| 7.5 | Alerts / iframe / new window (the-internet) | `switchTo()` | ⬜ stretch |
| 7.6 | README (architecture, how to run), jitsi pattern comparison (30 min, read only), mock interview | — | ⬜ |

---

## Coverage A: the 26 syllabus items (honest)
| # | Item | Where |
|---|---|---|
| 1 | OOP | 1.4 inheritance · 3.2 encapsulation · 3.5 polymorphism · 5.3 Page Objects |
| 2 | 8 primitives | int, boolean 1.3 · double 1.5 · long 2.2 · char 6.2 · float 6.5 · byte 7.1 (`byte[]`) · **short: quiz only, no natural place in a framework** |
| 3 | Casting | autoboxing 3.1 · upcast 5.1 · downcast 6.6, 7.1 · widening/narrowing 6.5 |
| 4 | Control flow | if 1.3 · for-each 2.2 · while 4.3 · switch 5.1, 6.5 · do-while 7.2 |
| 5 | Arrays | `Object[][]` 4.2, 5.4 · `double[]` 6.2 |
| 6 | Class, inner class, subclass, method | 1.3 · static nested Builder 3.2 · anonymous class 6.2 · subclasses 1.4, 5.3 |
| 7 | Interface, abstract class | abstract 1.4, 5.3 · interface 3.5, 7.1 |
| 8 | Access modifiers, static | 1.3 · protected 5.1 |
| 9 | hashCode / equals | 3.3 |
| 10 | Iterator / ListIterator | 6.4 / 5.6 |
| 11 | ArrayList / LinkedList | 6.1 / 5.6 |
| 12 | SortedSet | 6.3 |
| 13 | HashMap | 2.7, 3.1, 5.4 |
| 14 | Queue | 4.3 |
| 15 | Comparable / Comparator | 6.1 / 6.2 |
| 16 | Serialization | 4.3 (required) |
| 17–19 | InputStream, FileInputStream, BufferedInputStream | 1.3, 4.1 |
| 20–22 | OutputStream, FileOutputStream, BufferedOutputStream | 4.3, 7.1 |
| 23 | String / StringBuilder / StringBuffer / toString | 1.5 · 3.3 · 7.4 |
| 24 | Checked / unchecked exceptions | 1.3, 1.5, 5.1, 5.5 |
| 25 | Unit tests with assertions (JUnit) | UT-01, UT-02 (TestNG) · UT-04 in **JUnit 5** (7.4) |
| 26 | Debugging | first breakpoint 2.4, then a "debug it" step in every lesson |
| + | Stream API, generics, lambda | 2.5, 6.2, 6.3, 7.4 · 3.5 · 5.5, 6.2 |

## Coverage B: what a real API + UI framework needs
| Need | Where |
|---|---|
| Build, runner, suites, groups, params | 1.1, 1.2, 4.4 |
| Config per environment, `-D`, secrets | 1.3, 4.1 |
| Clear package structure, `src/main` vs `src/test` rule | 2.0 |
| HTTP methods, status codes, params, headers, cookies, auth | Day 2, 3.1 |
| JSON read, POJO serialize / deserialize, schema validation | 2.2–2.5, 3.2, 3.3, 3.6 |
| Client layer with request/response specs (no global state) | 3.4, 3.5 |
| Test data factory, data-driven, cleanup | 4.2, 4.3 |
| Logging (slf4j) + reporting (Allure, screenshots, summary) | 1.4, 3.4, 7.1, 7.4 |
| CI from Day 4 on | 4.6 |
| Driver management (ThreadLocal, browsers, headless) | 5.1 |
| Locators, explicit waits, Page Object Model | 5.2, 5.3, 5.5 |
| Lists, sorting, cart, checkout flows | Day 6 |
| Listener, retry, parallel | 7.1–7.3 |
| Debugging failures | every lesson from 2.4 |

## Review log
v2 (2026-12-24) after 3 reviews (interviewer, architect, teacher):
- days limited to 6 lessons + quiz + buffer
- test data is created before it is read (2.3 before 2.4)
- a ThreadLocal driver and request specs are added early, so parallel needs no rewrite
- added: JSON schema validation, deserialization, RequestSpecBuilder, env config, logging, CI on Day 4, Select, FluentWait, PageFactory compare, TestNG dependsOn/priority/@Parameters, JUnit 5 for UT-04
- changed: Serialization is now required (4.3) · `byte` now comes from screenshot `byte[]` · `short` stays quiz only
- the separate debugger lesson is replaced by a debug step in every lesson

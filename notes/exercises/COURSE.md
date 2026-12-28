# Course: 6 days (v3 final). Day 1–2 done · Day 3–4 core, all 26 items · Day 5–6 extra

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

## ⚡ PLAN: Day 3–4 touch ALL 26 syllabus items once · Day 5–6 polish + CI + interview
Rule: each lesson is the **smallest working version** (make it work). Later days polish, refactor, add more cases.
`#` column = Coverage A item numbers. CI / GitHub Actions, parallel, README → **Day 5–6**.
**If a day runs late:** never skip a ⭐ lesson; the others slide to the next day's buffer. ⭐ = framework design asked in every interview.
**Ready check (done):** `selenium-java` 4.55, `jackson-databind`, Chrome installed → no setup needed for Day 4.

**Split of the 32 remaining old lessons (Day 3–4 = must-have, Day 5–6 = extra)**
| Area | Remaining | Day 3–4 (core, minimal) | Day 5–6 (extra) |
|---|---|---|---|
| API (old 2.2–4.6) | 14 | 9 → A1–A5: 2.2 2.5 3.2 3.3 3.4 3.5 4.2 4.3 4.4 | 5 → C2–C5: 4.1 3.6 4.5 3.1 4.6 (+ C1 new) |
| UI (old 5.1–7.6) | 18 | 12 → B1–B6: 5.1 5.2 5.3 5.4 5.6 6.1 6.2 6.3 6.4 7.1 7.2 7.4 (+ 6.5 lite) | 6 → D1–D6: 5.5 6.5 6.6 7.5 7.3 7.6 |
| Java syllabus | 26 | **26/26 touched once** | repeat + interview Q&A |
Why Day 3–4 holds more than half: every syllabus item needs at least one lesson; each one is cut to the smallest version (1 test case, no polish). The extra test cases, polish, CI and interview prep go to Day 5–6.

**Day 3 (Fast A) · API framework + Java core (≈ 7.5 h)**
| # | What (merged lessons) | Java syllabus # | Time | Status |
|---|---|---|---|---|
| A1 ⭐ | Search + list: `GET /booking?firstname=` finds my id; `GET /booking` → `List<Integer>`; for-each then **Stream anyMatch** (2.5 + 2.2) | 4 for-each, 11 ArrayList, 2 long, + Stream | 45 m | ⬜ (after A2) |
| A2 ⭐ | `Booking` + `BookingDates` POJO, static nested **Builder**, send POJO, `as(Booking.class)`, compare whole object; `==` vs `equals` (3.2 + 3.3) | 1 encapsulation, 6 nested class, 9 equals/hashCode, 23 toString | 90 m | 🟡 POJO + setters + POST done; Builder, `as()` + equals left |
| A3 ⭐ | `ApiClient` interface → `AuthClient` + `BookingClient` with `RequestSpecification`; tests shrink to ~5 lines; generic `<T> T read(id, Class<T>)` (3.4 + 3.5) | 7 interface, 1 polymorphism, 8 access/static, 3 autoboxing, + generics | 80 m | ⬜ |
| A4 ⭐ | `@DataProvider` `Object[][]` create bookings + bad ids; groups smoke/regression + `@Parameters` (4.2 + 4.4) | 5 arrays 2D, 4 if | 50 m | ⬜ |
| A5 | Cleanup: created ids into `Queue<Integer>`, `@AfterClass` `while (!q.isEmpty()) delete(q.poll())`; save a `Booking` to file and read it back (`Serializable`, `ObjectOutputStream` → `BufferedOutputStream` → `FileOutputStream` and the Input side) (4.3) | 14 Queue, 4 while, 16 Serialization, 17–22 streams | 60 m | ⬜ |
| A6 | Exceptions round-up: custom checked vs unchecked in ConfigReader/clients, try-with-resources; debug one red test with a breakpoint | 24 exceptions, 26 debugging | 30 m | ⬜ |
| — | Quiz + notes + buffer | | 1 h | |

**Day 4 (Fast B) · UI framework + rest of the syllabus (≈ 7.5 h)**
| # | What (merged lessons) | Java syllabus # | Time | Status |
|---|---|---|---|---|
| B1 ⭐ | `Browser` enum + `switch` → `DriverManager` (`ThreadLocal<WebDriver>`), `WebDriver driver = new ChromeDriver()`; `BaseUiTest` headless from config (5.1) | 4 switch, 3 upcasting, 8 protected/final | 60 m | ⬜ next (write it yourself, simplest first) |
| B2 ⭐ | UI-01 login: abstract `BasePage` (explicit waits) + `LoginPage` POM; negative logins from DataProvider, expected errors in a `HashMap` (5.2 + 5.3 + 5.4) | 1 inheritance, 7 abstract, 6 subclass/super(), 13 HashMap, 23 String | 90 m | ⬜ |
| B3 ⭐ | Sort products (`Select`): names → `ArrayList`, prices → `double[]` via PriceParse; `Product implements Comparable` + `Comparator` (anonymous class → lambda); first letter `char` (6.1 + 6.2) | 15 Comparable/Comparator, 11 ArrayList, 5 `double[]`, 2 char, + lambda | 75 m | ⬜ |
| B4 | Cart: add 3 items, `Iterator.remove()` one; unique names in `TreeSet` (**SortedSet**), `Optional` find; cart total `double` vs `float`, `(int)` narrowing; page history in `LinkedList` + `ListIterator` (5.6 + 6.3 + 6.4 + 6.5 lite) | 10 Iterator/ListIterator, 11 LinkedList, 12 SortedSet, 2 float, 3 widening/narrowing | 75 m | ⬜ |
| B5 ⭐ | `ITestListener` screenshot on failure: `(TakesScreenshot) driver` → `byte[]` → `BufferedOutputStream`; retry flaky step with `do-while` (7.1 + 7.2) | 3 downcasting, 2 byte, 4 do-while, 20–22 | 50 m | ⬜ |
| B6 | Run summary with `StringBuilder` (vs `StringBuffer`); one **JUnit 5** unit test for PriceParse (trap: Surefire needs both TestNG and JUnit Platform providers); `short` quiz (7.4) | 23 StringBuilder/Buffer, 25 JUnit, 2 short | 40 m | ⬜ |
| — | Quiz + notes + buffer | | 1 h | |

After Day 4 every one of the 26 items has code in the framework (minimal). ✔

**Day 5 (Polish C) · API hardening + CI (≈ 7 h)**
| # | What (merged lessons) | Java syllabus # | Time | Status |
|---|---|---|---|---|
| C1 | `@BeforeMethod` fresh booking per test + `@AfterMethod` cleanup; remove `dependsOn` chain | — (TestNG lifecycle) | 50 m | ⬜ |
| C2 | Env config `-Denv=qa` → `qa.properties`, secrets from env vars (4.1) | 17–19 InputStream (again) | 45 m | ⬜ |
| C3 | JSON schema validation + response time + known-bug tests marked (3.6 + 4.5) | — | 60 m | ⬜ |
| C4 | PATCH partial update with `HashMap` body (3.1); more negative cases via DataProvider; clean-ups: BUG comments in AuthTest/BookingTest, `unit` package in regression.xml, HealthCheckTest → `api`, unused import in BaseApi | 13 HashMap, 5 arrays | 60 m | ⬜ |
| C5 | GitHub Actions: `mvn test` on push, Allure results as artifact (4.6) | — | 60 m | 🟡 workflow added (.github/workflows/tests.yml); UI suite + Allure HTML later |
| — | Quiz + notes + buffer | | 1.5 h | |

**Day 6 (Polish D) · UI advanced + interview (≈ 7 h)**
| # | What (merged lessons) | Java syllabus # | Time | Status |
|---|---|---|---|---|
| D1 | FluentWait + custom wait conditions with lambda (5.5) | 24 exceptions ignored in wait | 45 m | ⬜ |
| D2 | Full checkout flow + JavascriptExecutor (6.5 + 6.6) | 3 downcasting | 60 m | ⬜ |
| D3 | Alerts / frames / windows on the-internet (7.5) | — | 45 m | ⬜ |
| D4 | Parallel run (`parallel="methods"`, ThreadLocal proof) (7.3) | — | 40 m | ⬜ |
| D5 | README: architecture diagram, how to run, design decisions; compare with jitsi-meet-torture (7.6) | — | 45 m | ⬜ |
| D6 | Mock interview: explain framework + 26 syllabus Q&A | all | 60 m | ⬜ |
| — | Quiz + notes + buffer | | 1.5 h | |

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
| 2.0 | Project structure clean-up (15 min) | — | packages: `framework.api` (API tests), `framework.ui` (Day 5), `framework.unit` (utility tests only), `framework.base` (base classes); fix xml class names; DONE: test packages are `api`, `base`, `unit` (no `framework.` prefix in src/test); rule: `src/main` = framework code with no test library (config, models, utils, later clients, pages, driver); `src/test` = anything using TestNG (base classes, tests, listeners). jitsi-meet-torture puts everything in `src/test` (0 files in main), which is also valid. | ✅ |
| 2.1 | API-01 Health check → 201 | `GET /ping` | given/when/then | ✅ |
| 2.2 | API-17 Get all booking ids → JSON list | `GET /booking` | keep a `Response`; status, header, body, time (**long**); `List<Integer>` from jsonPath; for-each check | ⬜ · `L2.2-API-17-get-all-booking-ids.md` |
| 2.3 | API-04 Create booking → saved data | `POST /booking` | JSON body as String, `Content-Type`, extract id · `API-04-create-booking.md` | ✅ text block + `.formatted` |
| 2.4 | API-05 Get the booking you created + API-06 unknown id → 404 | `GET /booking/{id}` | path param, nested jsonPath (`bookingdates.checkin`), **first breakpoint** in the debugger | ✅ 6 fields · 🟡 delete chain (dependsOnMethods) needs auth + field fix; `@BeforeMethod` data setup parked |
| 2.5 | API-07 Search by name finds your booking | `GET /booking?firstname=&lastname=` | query params; for-each + `if` first, then refactor to **Stream anyMatch** | ⬜ **next** |
| 2.6 | API-02 / 03 Login token / wrong password (200 + "Bad credentials") | `POST /auth` | token; negative test that returns 200 | ✅ token + "Bad credentials" (200 bug) |
| 2.7 | API-08 / 09 Update with / without token → 200 / 403 | `PUT /booking/{id}` | **HashMap** headers, cookie | ✅ `UpdateBookingTest` (418 Accept trap) |

> **Old Day 3–7 below = detail reference only.** They are merged into Day 3 (Fast A) / Day 4 (Fast B) + Day 5 / Day 6 above; tick status in the Fast tables, not here.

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

## Coverage A: the 26 syllabus items → lessons of the final plan
| # | Item | Lessons (new plan) |
|---|---|---|
| 1 | OOP | A2 · A3 · B2 (+ Day 1–2 done parts) |
| 2 | 8 primitives | A1 · B3 · B4 · B5 · B6 |
| 3 | Casting | A3 · B1 · B4 · B5 · D2 |
| 4 | Control flow | A1 · A4 · A5 · B1 · B5 (+ Day 1–2 done parts) |
| 5 | Arrays | A4 · B3 · C4 |
| 6 | Class, inner class, subclass, method | A2 · B2 (+ Day 1–2 done parts) |
| 7 | Interface, abstract class | A3 · B2 |
| 8 | Access modifiers, static | A3 · B1 (+ Day 1–2 done parts) |
| 9 | hashCode / equals | A2 |
| 10 | Iterator / ListIterator | B4 |
| 11 | ArrayList / LinkedList | A1 · B3 · B4 |
| 12 | SortedSet | B4 |
| 13 | HashMap | B2 · C4 |
| 14 | Queue | A5 |
| 15 | Comparable / Comparator | B3 |
| 16 | Serialization | A5 |
| 17–19 | InputStream, FileInputStream, BufferedInputStream | A5 · C2 |
| 20–22 | OutputStream, FileOutputStream, BufferedOutputStream | A5 · B5 |
| 23 | String / StringBuilder / StringBuffer / toString | A2 · B2 · B6 (+ Day 1–2 done parts) |
| 24 | Checked / unchecked exceptions | A6 · D1 (+ Day 1–2 done parts) |
| 25 | Unit tests with assertions (JUnit) | B6 |
| 26 | Debugging | A6 |
| + | Stream API, generics, lambda | Stream A1 · B3 · generics A3 · lambda B3 · D1 |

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

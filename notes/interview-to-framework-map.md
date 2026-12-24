# Interview questions → where you BUILD them in the framework

Every question prepared in `interview-qa-oop-stream.md` (QA) and `interview-prep-java-oop.md` (PREP) is mapped to real framework code.
Rule: a question counts as learned only when the code exists and a test is green. Tick it here when it does.

Legend: ✅ built · ⬜ planned (test case / day) · ➕ new task added for this map (not in the 43 test cases)

---

## 1. OOP basics (PREP §1, §7 · QA §1)
| Question | Where in the framework | Status |
|---|---|---|
| Class vs object vs instance; what is a type | `ConfigReader` (class, never instantiated) vs `new Booking(...)` (objects) | ⬜ Day 2 |
| 4 pillars: encapsulation | `ConfigReader.props` is `private static`; page locators `private` | 🟡 `ConfigReader` ✅ · pages ⬜ Day 4 |
| 4 pillars: inheritance | `SmokeTest/HealthCheckTest extends BaseTest/BaseApiTest` | ✅ |
| 4 pillars: abstraction | `abstract BaseTest`, `abstract BasePage`; tests call `loginPage.login(u, p)` without knowing locators | 🟡 `BaseTest` ✅ · `BasePage` ⬜ Day 4 |
| 4 pillars: polymorphism | `WebDriver driver = new ChromeDriver()` / `new FirefoxDriver()` chosen at runtime | ⬜ Day 4 |
| Encapsulation vs abstraction | compare `Booking` (private fields + getters) with `BasePage` (hides waits) | ⬜ Day 2, 4 |
| Composition vs inheritance / is-a vs has-a | `LoginPage` **has-a** `WebDriver`; `BookingClient` **has-a** `RequestSpecification`; `LoginPage` **is-a** `BasePage` | ⬜ Day 3, 4 |
| `Object` class: methods every class inherits | `Booking` overrides `toString`, `equals`, `hashCode` from `Object` | ⬜ Day 2 |
| Why no multiple inheritance of classes | ➕ `BookingClient implements ApiClient, Loggable` (two interfaces, one class) | ➕ Day 3 |

## 2. Interface and abstract class (QA §2 · PREP §7)
| Question | Where | Status |
|---|---|---|
| What is an interface | `ApiClient` interface (`get`, `post`, `put`, `delete`); TestNG `ITestListener`; Selenium `WebDriver` | ⬜ Day 2, 4, 6 |
| Interface vs abstract class | `ApiClient` (contract, no state) vs `BasePage` (shared state `driver` + helper methods) | ⬜ Day 2, 4 |
| Implement once in the abstract class, subclasses inherit `implements` | `abstract BasePage implements Navigable` → `LoginPage` doesn't repeat `implements` | ➕ Day 4 |
| Interface / abstract class as a type | `ApiClient client = new BookingClient()`; `BasePage page = new LoginPage(driver)` | ⬜ Day 2, 4 |
| `default` methods in interfaces | ➕ `ApiClient.default Response getOk(String path)` | ➕ Day 3 |

## 3. Overloading vs overriding (QA §3 · PREP §7–8)
| Question | Where | Status |
|---|---|---|
| Overloading | ➕ `BookingClient.getBooking(int id)` and `getBooking(int id, String acceptHeader)`; `LoginPage.login()` / `login(String user, String pass)` | ➕ Day 3, 4 |
| Overriding + `@Override` | `Booking.toString/equals/hashCode`; `ScreenshotListener.onTestFailure`; `BasePage` methods overridden in pages | ⬜ Day 2, 6 |
| Overloading trap (`Integer` vs `Double` arguments) | ➕ UT: `PriceFormat.format(int)` vs `format(double)` called with `5` and `5.0` | ➕ Day 5 |
| Can a static method be overridden (no: hiding) | ➕ one-line demo in UT-07 debug exercise | ➕ Day 6 |

## 4. `static`, `final`, access modifiers (QA §4 · PREP §4, §7, §11)
| Question | Where | Status |
|---|---|---|
| What `static` means; static vs instance | `ConfigReader`, `PriceParse`, `RestAssured.baseURI` (global) | ✅ |
| Why a static method can't use `this` | `ConfigReader.getString` has no `this`; `BasePage.click()` needs `this.driver` | 🟡 ✅ / ⬜ Day 4 |
| Why `main` is static / why test methods aren't | TestNG creates the test object, calls instance methods | ✅ (section 13) |
| `final` variable / method / class; `final` vs `finally` | `final class ConfigReader`, `private static final Properties`; `finally { driver.quit(); }` | 🟡 ✅ / ⬜ Day 4 |
| `private` / default / `protected` / `public` | `protected WebDriver driver` in `BaseUiTest`; package-private helper in `framework.utils` | 🟡 ✅ private/public · ⬜ protected Day 4 |
| `ThreadLocal` vs `static` for the driver | parallel `DriverFactory` | ⬜ Day 6 |

## 5. Constructors (PREP §5)
| Question | Where | Status |
|---|---|---|
| Constructor, default constructor, mandatory fields | `Booking(firstname, lastname, ...)`; `LoginPage(WebDriver driver)` | ⬜ Day 2, 4 |
| Constructor overloading + `this(...)` | ➕ `BookingDates(String in, String out)` and `BookingDates(LocalDate in, int nights)` calling `this(...)` | ➕ Day 2 |
| `super(...)` | `LoginPage(WebDriver d) { super(d); }`; `ConfigException` calls `super(message, cause)` | 🟡 ✅ / ⬜ Day 4 |
| Private constructor | `ConfigReader`, `PriceParse`; `Booking.Builder` pattern (private `Booking(Builder b)`) | 🟡 ✅ / ⬜ Day 2 |
| `void` on a constructor turns it into a method | ➕ planted bug in UT-07 | ➕ Day 6 |

## 6. `==`, `equals`, `hashCode` (QA §5 · PREP §2)
| Question | Where | Status |
|---|---|---|
| `==` vs `equals()` | UI-02/03: compare error messages with `equals`, show why `==` on Strings is wrong | ⬜ Day 4 |
| Why compare Strings with `equals` (String pool) | ➕ UT: `new String("a") == "a"` is false, `"a" == "a"` is true, `equals` true | ➕ Day 2 |
| Which classes already override equals/hashCode | `String`, `Integer` (API-07 `List<Integer>.contains(id)`) | ⬜ Day 2 |
| What `hashCode` is; what `HashSet.add` does | UT-03: `Set<Booking>` with two equal bookings → size 1 | ⬜ Day 2 |
| Override `equals` without `hashCode` → bug | ➕ UT-03b: comment out `hashCode`, watch `HashSet` size become 2 | ➕ Day 2 |
| Contract: equal → same hash; same hash ≠ equal ("Aa"/"BB") | ➕ UT-03c: assert `"Aa".hashCode() == "BB".hashCode()` but not equal | ➕ Day 2 |
| `ArrayList.contains` uses only `equals` | API-04: `List<Booking>.contains(expected)` | ⬜ Day 2 |
| `HashMap` uses the key's hashCode/equals | API-08 headers map; ➕ `Map<Booking, Integer>` booking → id | ⬜ Day 3 |
| API response equals request POJO | API-04: `assertEquals(response.as(Booking.class), request)` | ⬜ Day 2 |

## 7. Collections (QA §6 · PREP §11)
| Question | Where | Status |
|---|---|---|
| List vs Set vs Map; why not `new List<>()` | product names `List`, unique names `Set`, headers `Map` | ⬜ Day 3, 5 |
| HashSet vs LinkedHashSet vs TreeSet | UI-09 `TreeSet` sorted names; ➕ `LinkedHashSet` keeps page order | ⬜ Day 5 |
| `List<X> x = new ArrayList<>()` (program to the interface) | all lists in pages and clients | ⬜ Day 5 |
| `List.of` (immutable) vs `new ArrayList<>(...)` | ➕ UT: `List.of(...).add()` → `UnsupportedOperationException` | ➕ Day 5 |
| Array vs ArrayList | UI-08 `double[]` prices + `Arrays.sort` vs `List<Double>` | ⬜ Day 5 |
| ArrayList vs LinkedList | UT-05 action history (`LinkedList.removeFirst`) | ⬜ Day 4 |
| Is `List.sort` stable | UI-06..08 sort by price, ties keep name order (`thenComparing`) | ⬜ Day 5 |
| Iterator / ListIterator / `ConcurrentModificationException` / `removeIf` | UI-11 cart `Iterator.remove`, UT-06 `ListIterator.set` | ⬜ Day 5 |
| Queue | API-15 cleanup `ArrayDeque` | ⬜ Day 3 |
| Comparable vs Comparator | UI-06 `Product implements Comparable`, UI-07/08 `Comparator` | ⬜ Day 5 |

## 8. Primitives, wrappers, casting (QA §7 · PREP §2)
| Question | Where | Status |
|---|---|---|
| 8 primitives | `int` timeout ✅, `boolean` headless ✅, `double` price ✅, `long` response time (API-14), `char` '$' (UI-08), `float` tax (UI-13), `byte` retries, `short` | 🟡 |
| `int` vs `Integer`, `long` vs `Long`, null-able wrapper | booking id `Integer` from JSON (can be null); `count()` returns `long` | ⬜ Day 2 |
| Wrapper traps: `Integer` cache 127 vs 128, unboxing `null` → NPE | ➕ UT-09: `Integer a=127,b=127` → `a==b` true; 128 → false; `int x = (Integer) null` → NPE | ➕ Day 2 |
| `7 / 2` vs `7 / 2.0`; `int x = 3.9` | UI-13 price math: integer division bug in item count average | ⬜ Day 6 |
| Widening / narrowing | `int` cents → `double` price (widening); `(int) price` (narrowing) | ⬜ Day 5 |
| Autoboxing / unboxing | `Queue<Integer>` ids (API-15), `List<Double>` prices | ⬜ Day 3, 5 |
| Upcasting / downcasting, `instanceof` | `(TakesScreenshot) driver`, `(JavascriptExecutor) driver`, `jsonPath().get()` → `(Integer)` | ⬜ Day 2, 6 |
| Overflow | ➕ UT: `Integer.MAX_VALUE + 1` | ➕ Day 2 |
| Money: `double` vs `BigDecimal` | UI-13 totals (delta) + explain `BigDecimal` | ⬜ Day 6 |
| Default values of fields | `Booking` built without `depositpaid` → `false`; `Integer` → `null` | ⬜ Day 2 |

## 9. Exceptions (QA §8, §10–12)
| Question | Where | Status |
|---|---|---|
| Checked vs unchecked; `throws` chain | `ConfigException`, `BaseTest.setup() throws` | ✅ |
| Wrap with cause | `PriceParse` wraps `NumberFormatException` | ✅ |
| `try/catch/finally`, `finally driver.quit()` | `BaseUiTest.@AfterMethod` | ⬜ Day 4 |
| `TimeoutException`, `NoSuchElementException`, `StaleElementReferenceException` | UI-17, `BasePage` waits | ⬜ Day 4, 6 |
| Custom unchecked exception | `FrameworkException` thrown by `DriverFactory` for an unknown browser | ⬜ Day 4 |
| `Error` vs `Exception` | explain with `StackOverflowError` in UT-07 debug exercise | ➕ Day 6 |
| Can a lambda throw a checked exception | ➕ `assertThrows(ConfigException.class, () -> ConfigReader.load(...))` works because `assertThrows` takes a `ThrowingRunnable` | ✅ (explain) |

## 10. String, StringBuilder, toString, enum (PREP §8–10)
| Question | Where | Status |
|---|---|---|
| String immutable, `trim/replace/isBlank` | `PriceParse` | ✅ |
| `isEmpty` vs `isBlank` | ➕ UT-02b: `"   ".isEmpty()` false vs `isBlank()` true | ➕ Day 2 |
| `StringBuilder` vs `StringBuffer` vs `+` | UT-04 `ReportBuilder` | ⬜ Day 6 |
| Why override `toString`; when it's called automatically | `Booking.toString` shows up in assert messages and Allure | ⬜ Day 2 |
| `"text" + null` doesn't crash, `null.name()` does | ➕ `Booking.toString` with a null field | ➕ Day 2 |
| enum: why not String; fields/constructor/methods; default null | `Browser` enum (`CHROME("chrome")`), `switch (browser)`, `Browser.valueOf(config)` | ⬜ Day 4 |

## 11. Encapsulation: getters, setters, validation (PREP §10)
| Question | Where | Status |
|---|---|---|
| Private fields + getters; why not `public` fields | `Booking`, `Product` | ⬜ Day 2, 5 |
| Setter validation, refuse invalid values | `Booking.Builder.build()` throws `IllegalArgumentException` if firstname is blank | ➕ Day 2 |
| Getters not static; when `this.` is required | `Booking` getters, `this.firstname = firstname` | ⬜ Day 2 |

## 12. Arrays and control flow (PREP §11)
| Question | Where | Status |
|---|---|---|
| Array creation, can't grow, for vs for-each | `Object[][]` DataProvider (API-13, UI-04); `String[] users` | ⬜ Day 3, 4 |
| `Arrays.sort`, `Arrays.copyOf`, multi-dimensional | UI-08 prices; DataProvider is 2D | ⬜ Day 5 |
| `switch`, `while`, `do-while` | `DriverFactory` switch (Day 4), API-15 while (Day 3), UI-17 do-while (Day 6) | ⬜ |

## 13. Stream API (QA §9)
| Question | Where | Status |
|---|---|---|
| Stream vs collection; pipeline; lazy; single use | UI-19 products under $20 | ⬜ Day 5 |
| `filter` / `map` / method reference | UI-08 `texts.stream().map(PriceParse::parse)` | ⬜ Day 5 |
| `anyMatch`, `count` returns `long` | API-07 created id in the filter result | ⬜ Day 2 |
| `max/min/findFirst` → `Optional` | UI-19 cheapest / most expensive | ⬜ Day 5 |
| `toList()` vs `Collectors.toList()` | UI-08 (unmodifiable) + ➕ UT asserting `add` fails | ⬜ Day 5 |
| `mapToDouble().sum()` | UI-13 item total | ⬜ Day 6 |
| `groupingBy` + `counting` | UT-08 report summary | ⬜ Day 6 |
| `flatMap` | ➕ API: list of bookings → stream of all additionalneeds words | ➕ Day 3 |
| `forEach` vs `peek`; print and count | UT-08 debug print | ⬜ Day 6 |
| Parallel streams (and why not in tests) | explain with `ThreadLocal` driver | ⬜ Day 6 |
| Stream vs for-loop | UI-11 Iterator.remove (loop needed) vs UI-19 (stream) | ⬜ Day 5 |

## 14. TestNG, REST, Selenium, framework design (QA §10–13 + plan "Interview extras")
| Question | Where | Status |
|---|---|---|
| Suite structure, lifecycle annotations, `-D`, `-Dtest` | suites, `LifeCycleTest`, `BaseTest` | ✅ |
| Unit test vs API test; test without assert = false green | `PriceParserTest`, `HealthCheckTest` | ✅ |
| `given/when/then`, status codes, logging, Allure | `HealthCheckTest`, `BaseApiTest` | ✅ |
| groups, DataProvider, SoftAssert, retry, parallel, listeners | see plan "Interview extras" | ⬜ Day 2–6 |
| REST idempotency, serialization, RequestSpecification, schema, auth | see plan "Interview extras" | ⬜ Day 2–3 |
| Selenium locators, waits, POM/PageFactory, Actions, alerts/frames/windows, headless/Grid | see plan "Interview extras" | ⬜ Day 4–6 |

---

## Note (updated)
The ➕ "Java trick" unit tests (String pool, Integer cache, overflow, isEmpty/isBlank...) were **dropped**: unit tests are only for framework utilities. Those questions stay as interview Q&A; the ➕ rows that are real framework code (overloading in clients, constructor chaining in pages, interfaces) stay. Learning order and days: `exercises/COURSE.md`.

---

## 15. Patterns learned from jitsi-meet-torture (read only, never copied)
> ⚠️ jitsi-meet-torture (open source: https://github.com/jitsi/jitsi-meet-torture) is used only to learn patterns. **Don't copy any of its code** into this repo. Read the file, close it, then write your own version for Restful Booker / Sauce Demo. Only the **idea** comes from jitsi; the code is yours.
> Paths are relative to `jitsi-meet-torture/src/test/java/org/jitsi/meet/test/`.

| Pattern / interview topic | Read in jitsi | Rebuild yourself in this framework | Day |
|---|---|---|---|
| Abstract base test + **generics** `<P extends Participant>` | `base/AbstractBaseTest.java:34` | `abstract BaseTest` ✅; ➕ `BasePage<T extends BasePage<T>>` for fluent `return this` | 1 ✅ · 4 |
| Abstract class holding a driver, **bounded generics** `<T extends WebDriver>` | `base/Participant.java:36` | `abstract BasePage` with `protected WebDriver driver` | 4 |
| **Factory** pattern (abstract factory) | `base/ParticipantFactory.java:26` | `DriverFactory.create(Browser)` | 4 |
| **enum** with methods + `switch` | `base/ParticipantType.java:90` | `Browser` enum + `switch` in `DriverFactory` | 4 |
| Properties file merged with `System.getProperties()` (`-D` override) | `base/TestSettings.java:42–65` | `ConfigReader.getString` checks `System.getProperty` first ✅ | 1 ✅ |
| Reading a file with `FileInputStream` | `util/PropertiesUtils.java:36` | `ConfigReader.load` (with `BufferedInputStream` + try-with-resources) ✅ | 1 ✅ |
| **Listener** `implements ITestListener` (interface!) + screenshots/logs on failure | `base/FailureListener.java:29, 47–95` | `ScreenshotListener implements ITestListener` | 6 |
| **Custom exception** | `util/ValidationError.java:19` | `ConfigException` ✅ (checked), `FrameworkException` (unchecked) | 1 ✅ · 4 |
| **`Cloneable` / `clone()`** + downcast `(JitsiMeetUrl) super.clone()` | `base/JitsiMeetUrl.java:31, 229–233` | ➕ `Booking.copy()` (or copy constructor) for API-10 "same booking except firstname"; explain clone vs copy constructor | 3 |
| `hashCode()` used as an id | `base/Participant.java:286` | contrast: `Booking.hashCode` for `HashSet` (UT-03) | 2 |
| Downcast to `JavascriptExecutor` | `ConnectionTimeTest.java:183` | UI-18 reset app state | 5 |
| `Object[][]` data | `MalleusJitsificus.java:84` | `@DataProvider` API-13, UI-04 | 3, 4 |

**Not in jitsi** (so this framework adds them): `char`/`short`, array copy, `equals`/`hashCode` override, `Iterator`, `SortedSet`, `Queue`, `Comparable`/`Comparator`, buffered streams, `ObjectOutputStream`, a custom checked exception, RestAssured.

### How to use jitsi for learning (safe)
1. Before building a part (e.g. `DriverFactory` on Day 4), open the jitsi file in the row above and read it for 10 minutes.
2. Answer for yourself: what problem does it solve? Which Java feature does it use?
3. Close it and write **your own** smaller version here. Never paste.
4. Day 7: write 3–5 sentences per pattern in `notes/` comparing your version with jitsi. That makes a strong interview story ("I studied a real production framework and…").

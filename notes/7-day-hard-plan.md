# 7-Day Hard Plan: Java Core + Test Automation Framework

**Budget:** 7 days × 7 h (+1 h review in the evening).
**Daily schedule:** 08:30–12:00 block A · 13:30–17:00 block B · 20:00–21:00 review.

## Rules
1. **No next block until the deliverable compiles and runs.**
2. **Timebox:** stuck for more than 20 minutes → ask, don't keep guessing.
3. **End of every day:** a 10-question quiz. **Pass = 8/10**; otherwise redo the weak block the next morning, before the new plan.
4. **Every day ends with a `git push`.**
5. Write the code yourself; AI only gives hints, templates and reviews.

---

## Day 1: Java core + OOP
**Folder:** `src/animal/`, `src/core/`

| Time | Task | Deliverable | Done when |
|---|---|---|---|
| 08:30–10:30 | Exercise 3: `ISound`, `Sex` enum, `abstract Animal` (`protected`), `Dog`, `Frog`, `Cat`, `Kitten`, `Tomcat` | `src/animal/*.java` | Kitten is always FEMALE, Tomcat always MALE, no public `setSex` |
| 10:30–12:00 | `AnimalTest`: `Animal[]`, polymorphic `makeSound()`, **static** `averageAge(Animal[], Class)` per kind | `src/animal/AnimalTest.java` | prints the average age for each of the 5 kinds |
| 13:30–14:30 | 8 primitives: size, range, default value, overflow (`Integer.MAX_VALUE + 1`), casting | `src/core/PrimitivesDemo.java` | prints a table of all 8 types |
| 14:30–15:30 | Control flow: `while`, `do-while`, classic `switch`, new `switch ->` | `src/core/ControlFlowDemo.java` | a console menu loop that exits on 0 |
| 15:30–16:15 | Arrays: `Arrays.copyOf`, `System.arraycopy`, `Arrays.sort`, `int[][]` | `src/core/ArraysDemo.java` | prints a 3×3 matrix and its transpose |
| 16:15–17:00 | Inner class, static nested, anonymous class | `src/core/NestedDemo.java` | explains when to use `static` |
| 20:00–21:00 | **Quiz day 1** | — | ≥ 8/10 |

## Day 2: Collections
**Folder:** `src/collections/`

| Time | Task | Deliverable | Done when |
|---|---|---|---|
| 08:30–10:00 | Override `equals`/`hashCode` in `gsm/Call`; test with `ArrayList.remove`, `HashSet`, `HashMap` key | `CallEqualsDemo.java` | `deleteCallHistory(new Call(same values))` removes it; `HashSet` size = 1 |
| 10:00–11:00 | `Iterator.remove`, `ListIterator.set/add/previous`, `removeIf`; reproduce `ConcurrentModificationException` | `IteratorDemo.java` | removes the longest call safely (finishes GSM task 12) |
| 11:00–12:00 | `ArrayList` vs `LinkedList`: timing get(i) / add(0) for 100k items | `ListBenchmark.java` | explains the numbers (O(1) vs O(n)) |
| 13:30–14:30 | `HashMap`: `put`, `get`, `getOrDefault`, `merge`, `entrySet` loop; word count | `MapDemo.java` | counts words in a sentence |
| 14:30–15:15 | `TreeSet` / `SortedSet`: `first`, `last`, `headSet`, `tailSet` | `SortedSetDemo.java` | unique sorted names from the HR lists |
| 15:15–16:00 | `Queue` / `Deque`: `offer`, `poll`, `peek`, `ArrayDeque` as a stack; `PriorityQueue` | `QueueDemo.java` | simulates a waiting line |
| 16:00–17:00 | `Comparable` (`Student implements Comparable`) vs `Comparator` | `hr/` changes | `Collections.sort(students)` works without a comparator |
| 20:00–21:00 | **Quiz day 2** | — | ≥ 8/10 |

## Day 3: String, exceptions, I/O, tests, debug
**Folder:** `src/io/`, `src/strings/`

| Time | Task | Deliverable | Done when |
|---|---|---|---|
| 08:30–09:30 | `String` vs `StringBuilder` vs `StringBuffer`: 50k appends, measure time | `StringBenchmark.java` | real numbers + the thread-safety explanation |
| 09:30–11:00 | `try/catch/finally`, multi-catch, try-with-resources, custom **checked** `InvalidDataException` and unchecked exception | `ExceptionDemo.java` | the program never crashes on bad input |
| 11:00–12:00 | `FileOutputStream` + `BufferedOutputStream`: write the workers to `workers.csv` | `CsvWriter.java` | the file exists and opens correctly |
| 13:30–14:30 | `FileInputStream` + `BufferedInputStream` (+ `BufferedReader`): read it back into `List<Worker>` | `CsvReader.java` | 10 workers loaded, equal to the originals |
| 14:30–15:30 | Serialization: `ObjectOutputStream`/`ObjectInputStream`, `Serializable`, `transient`, `serialVersionUID` | `SerializationDemo.java` | save → load → `transient` field is null/0 |
| 15:30–16:30 | Unit tests (JUnit 5 + TestNG asserts): `Student`, `Worker.moneyPerHour`, `assertThrows` | `test/` | all green |
| 16:30–17:00 | Debug: breakpoint, step over/into, watch, conditional breakpoint, on a planted bug | — | bug found with the debugger |
| 20:00–21:00 | **Quiz day 3** + push | — | ≥ 8/10 |

## Day 4: Framework setup (Maven + TestNG)
**Folder:** `framework/` (Maven project)

| Time | Task | Deliverable | Done when |
|---|---|---|---|
| 08:30–10:00 | `pom.xml`: TestNG 7, RestAssured 5, Selenium 4, Jackson; Surefire plugin; folder layout | `framework/pom.xml` | `mvn test` → "Tests run: 1, Failures: 0" |
| 10:00–12:00 | TestNG: all annotations + order, `testng.xml`, groups, `priority`, `dependsOnMethods`, `enabled` | `tests/TestNgBasicsTest.java` | explains the printed run order |
| 13:30–14:30 | `@DataProvider` (`Object[][]`), `SoftAssert` vs `Assert` | `tests/DataDrivenTest.java` | one test runs 5 times |
| 14:30–16:00 | `config.properties` + `ConfigReader` (private ctor, static, `-D` override), `ConfigException` (checked) | `config/ConfigReader.java` | `mvn test -Dbrowser=firefox` overrides the file |
| 16:00–17:00 | `abstract BaseTest`, `BaseApiTest`, `BaseUiTest` (`protected` fields) | `tests/base/` | an empty API and UI test both run |
| 20:00–21:00 | **Quiz day 4** + push | — | ≥ 8/10 |

## Day 5: API testing (RestAssured, Restful Booker)
**Target:** https://restful-booker.herokuapp.com

| Time | Task | Deliverable | Done when |
|---|---|---|---|
| 08:30–10:00 | `given/when/then`, status code, body asserts, `JsonPath`, logging | `tests/api/HealthCheckTest.java` | `GET /ping` and `GET /booking` pass |
| 10:00–12:00 | POJOs `Booking`, `BookingDates` + static nested `Builder`, `equals`/`hashCode`, `toString` | `models/` | request object `equals` the response object |
| 13:30–15:00 | CRUD: create → get → update (token via `/auth`) → partial update → delete | `tests/api/BookingCrudTest.java` | 5 tests green, run in order |
| 15:00–16:00 | `BookingClient implements ApiClient`; headers `HashMap`; created ids in a `Queue<Integer>`, deleted in `@AfterClass` | `api/` | no test data left behind |
| 16:00–17:00 | Negative tests + data-driven create from `bookings.csv` | `tests/api/BookingNegativeTest.java` | 404/403 cases asserted |
| 20:00–21:00 | **Quiz day 5** + push | — | ≥ 8/10 |

## Day 6: UI testing (Selenium, Sauce Demo)
**Target:** https://www.saucedemo.com

| Time | Task | Deliverable | Done when |
|---|---|---|---|
| 08:30–10:00 | `enum Browser`, `DriverFactory` (`switch`), headless option, implicit vs explicit wait | `ui/DriverFactory.java` | opens Chrome and reads the page title |
| 10:00–12:00 | Page Objects: `LoginPage`, `InventoryPage`, `CartPage` (private locators, public actions) | `ui/pages/` | the test contains no `By.` |
| 13:30–14:30 | `LoginTest`: valid, locked-out, wrong password (data-driven) | `tests/ui/LoginTest.java` | 3+ cases green |
| 14:30–15:45 | `ProductSortTest`: read `List<Product>`, sort with `Comparator`/`Comparable`, compare with the 4 page sorts | `tests/ui/ProductSortTest.java` | 4 sorts verified |
| 15:45–17:00 | `ScreenshotListener implements ITestListener`: `(TakesScreenshot) driver` → `FileOutputStream`; `(JavascriptExecutor)` scroll | `listeners/` | a forced failure saves a PNG |
| 20:00–21:00 | **Quiz day 6** + push | — | ≥ 8/10 |

## Day 7: Consolidate + interview
| Time | Task | Done when |
|---|---|---|
| 08:30–10:30 | Read jitsi-meet-torture: `AbstractBaseTest` → `WebTestBase` → `DisplayNameTest`, `ParticipantType`, `FailureListener`, `TestSettings`; compare with your framework | can explain its architecture in 2 minutes |
| 10:30–12:00 | Clean up: README (how to run), `.gitignore`, remove dead code, `mvn test` all green | repo is presentable |
| 13:30–15:30 | Review `notes/` Q&A: OOP, collections, equals/hashCode, exceptions, Stream, TestNG, RestAssured, Selenium | — |
| 15:30–17:00 | **Mock interview** (theory + live coding + "explain your framework") | ≥ 80% answered well |
| 20:00–21:00 | Make a list of weak topics for later | — |

---

## Progress
- [ ] Day 1 · quiz __/10
- [ ] Day 2 · quiz __/10
- [ ] Day 3 · quiz __/10
- [ ] Day 4 · quiz __/10
- [ ] Day 5 · quiz __/10
- [ ] Day 6 · quiz __/10
- [ ] Day 7 · mock interview __%

## Cut list (if behind schedule)
Drop in this order: LinkedList benchmark → PriorityQueue → `ListIterator.add` → CSV data-driven API test → `JavascriptExecutor` → partial update. **Never drop:** equals/hashCode, Comparable/Comparator, exceptions, I/O, TestNG basics, CRUD, Page Object, screenshot listener.

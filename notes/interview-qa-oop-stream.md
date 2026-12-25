# Java Interview Q&A: OOP, Collections, equals/hashCode, Exceptions, Stream API

---

## 1. The 4 pillars of OOP

**Q: What are the 4 pillars of OOP?**
**Answer:**
- **Encapsulation:** hide the data (`private` fields) and control access through methods that validate (getters/setters, constructors calling setters). Goal: the object can never be in a bad state.
- **Inheritance:** a child class reuses the parent's fields and methods (`extends`, "is-a"). Every class extends `Object` automatically.
- **Polymorphism:** one call, different behavior depending on the real object (`a.makeSound()` → "Gau gau" / "Meo meo"). Works through overriding, via a parent class or an interface.
- **Abstraction:** show *what* something does, hide *how*. Tools: `abstract class` and `interface`.

**Q: Encapsulation vs abstraction?**
**Answer:** Encapsulation hides the **data** to keep it safe (`private` + validation). Abstraction hides the **complexity** to make things simple (`interface`, `abstract class`). Encapsulation protects; abstraction simplifies. Example: an ATM shows only buttons (abstraction) and won't let you edit your balance directly (encapsulation).

**Q: Is polymorphism the same as using an interface?**
**Answer:** No. Polymorphism is the idea (one call, many behaviors). An interface is one tool for it; a parent class (even `Object`) is another. Overriding is what makes the behavior differ.

**Q: Abstraction vs `abstract class` vs `Object` class?**
**Answer:** Abstraction is an OOP idea. `abstract` is a Java keyword (a class you can't `new`), one way to apply abstraction. `Object` is a real class, the root parent of every class (part of inheritance); it is not abstract.

**Q: Composition vs inheritance?**
**Answer:** Inheritance is "is-a" (`Student extends Human`). Composition is "has-a" (`GSM` has a `Battery`). Prefer composition when the relation isn't truly "is-a".

---

## 2. Interface vs abstract class

**Q: What is an interface?**
**Answer:** A contract: a list of methods a class must have, without saying how. A class `implements` it and must write every method (with `@Override`, `public`), or it won't compile.

**Q: Abstract class vs interface?**
**Answer:**
| | Abstract class | Interface |
|---|---|---|
| Meaning | is-a (family) | can-do (skill) |
| Keyword | `extends` | `implements` |
| How many per class | only 1 | many (`implements A, B`) |
| Fields | any, per object | only constants (`public static final`) |
| Constructor | yes (called via `super(...)`) | no |
| Methods with body | yes | only `default` / `static` (Java 8+) |
| `new` it directly | no | no |

> "An abstract class is a base class with shared state and code; a class can extend only one. An interface is a contract of methods; a class can implement many. I use an abstract class for is-a with shared state, and an interface for a capability."

**Q: If an abstract class implements an interface, must its subclasses write `implements` again?**
**Answer:** No, they inherit the contract. The abstract class may leave the method unwritten; the first concrete (non-abstract) subclass must write it.

**Q: Can you use an abstract class or interface as a type?**
**Answer:** Yes: `Animal a = new Dog()`, `ISound s = new Dog()`, `Animal[]`, `List<Human>`, method parameters. The **variable's type** decides which methods you can call: `ISound s` can only call `makeSound()`.

---

## 3. Overloading vs overriding

**Q: Overloading vs overriding?**
**Answer:**
| | Overloading | Overriding |
|---|---|---|
| Where | same class | child rewrites parent/interface method |
| Parameters | different | identical |
| `@Override` | no | yes |
| Chosen at | compile time (by arguments) | runtime (by real object) |
| Example | 3 `Display(...)` constructors | `toString()`, `makeSound()` |

**Q: Why use `@Override`?**
**Answer:** The compiler checks you really override something. A typo like `makesound()` becomes a compile error instead of a silent new method.

**Q: What is the overloading trap with `Display(Integer)` and `Display(Double)`?**
**Answer:** `new Display(5)` picks the Integer version (5 colors, not 5 inches), and `new Display(null)` is a compile error: it's ambiguous.

---

## 4. `static`

**Q: What does `static` mean?**
**Answer:** It belongs to the **class**, not to each object. There's only one copy, used as `ClassName.member`, and it exists without any `new`.

**Q: Why can't a static method use `this`?**
**Answer:** There's no object in front of the dot, so there's no `this`. It must receive objects as parameters (like `logGSM(GSM gsm)`).

**Q: Why is `main` static?**
**Answer:** When the program starts no object exists yet, so Java needs a method it can call without `new`.

**Q: Can a static method be overridden?**
**Answer:** No. Overriding picks the version at runtime from the object; static methods have no object and are chosen at compile time.

---

## 5. `equals()` and `hashCode()`

**Q: `==` vs `equals()`?**
**Answer:** `==` on objects compares the **address** (same object?). `equals()` compares the **value**, but only if the class overrides it. The default `equals()` from `Object` behaves like `==`.

**Q: Why compare Strings with `equals()`?**
**Answer:** `String` is a reference type, so `==` checks the address. Literals share one object in the String pool, so `==` is sometimes `true` and sometimes `false`: unreliable. `equals()` always compares the text.

**Q: Which classes already override `equals()` and `hashCode()`?**
**Answer:** `String`, the wrappers (`Integer`, `Double`...), collections (`ArrayList`...). Your own classes don't; they inherit the default from `Object`.

**Q: What is `hashCode()`?**
**Answer:** A method that returns an `int` computed from the object's value. `HashSet`/`HashMap` use it to pick a **bucket**, so they check one bucket instead of every element (about O(1) instead of O(n)).

**Q: What does `HashSet.add(x)` do inside?**
**Answer:** It calls `x.hashCode()` to find the bucket. If the bucket is empty, it adds `x`. Otherwise it calls `equals()` against the objects in that bucket: a match → not added (returns `false`); no match → added (returns `true`).

**Q: Why must you override `hashCode()` when you override `equals()`?**
**Answer:** Hash collections call `hashCode()` first. Two equal objects with different hash codes land in different buckets, `equals()` is never called on them, and duplicates get in (`set.size()` = 2, `contains()` = false, `map.get()` = null). Use the same fields in both, e.g. `Objects.hash(field1, field2)`.

**Q: If `a.equals(b)`, must the hash codes match? And the reverse?**
**Answer:** Equal → same hash code: **required**. Same hash code → equal: **not guaranteed** (a collision, e.g. `"Aa"` and `"BB"` both have 2112). That's why `equals()` is still called inside the bucket.

**Q: Only `equals()` overridden: does `ArrayList.contains(b2)` work?**
**Answer:** Yes. `ArrayList` (`contains`, `remove`, `indexOf`) uses only `equals()`. A missing `hashCode()` only breaks hash-based collections.

**Q: Does `HashMap` use the hashCode/equals of the key or the value?**
**Answer:** The **key**. Keys are unique; values can repeat. `put` with an existing key replaces the value.

---

## 6. Collections: List, Set, Map, arrays

**Q: List vs Set vs Map?**
**Answer:** `List`: ordered, duplicates allowed. `Set`: no duplicates. `Map`: key → value, keys unique, values may repeat.

**Q: Why can't you write `new Set<>()` or `new List<>()`?**
**Answer:** They are interfaces. Use an implementation: `HashSet` / `LinkedHashSet` / `TreeSet`, `ArrayList` / `LinkedList`.

**Q: HashSet vs LinkedHashSet vs TreeSet?**
**Answer:** Order only: HashSet = no guaranteed order (fastest), LinkedHashSet = insertion order, TreeSet = sorted (uses `compareTo`/`Comparator`, not `hashCode`).

**Q: Why `List<Student> x = new ArrayList<>()` instead of `ArrayList<Student> x`?**
**Answer:** Program to the interface: you can switch the implementation in one place without changing the rest of the code.

**Q: `List.of(...)` vs `new ArrayList<>(...)`?**
**Answer:** `List.of` is immutable: `add`/`remove`/`sort` throw `UnsupportedOperationException`. Wrap it: `new ArrayList<>(List.of(...))`.

**Q: Array vs ArrayList?**
**Answer:** An array has a fixed size, no methods (`arr[0]`, `arr.length`), and can hold primitives (`int[]`). `ArrayList` is a resizable array: internally an `Object[]` that is replaced by a bigger copy (~1.5×) when full; it has methods (`add`, `remove`, `contains`, `size()`) and holds only objects (`ArrayList<Integer>`, never `ArrayList<int>`).

**Q: Is `List.sort` stable?**
**Answer:** Yes: equal elements keep their original order. `.reversed()` reverses the comparison, not the list, so ties still keep insertion order.

---

## 7. Primitives and wrappers

**Q: `long` or `Long`, `int` or `Integer`?**
**Answer:** Use the primitive unless `null` means something or you need a collection type (`List<Long>`). `count()` returns `long` and is never null, so use `long`.

**Q: Why does `count()` return `long`?**
**Answer:** `int` stops at about 2.1 billion; a stream can have more elements. You can cast with `(int) count` if you're sure it's small.

**Q: Classic wrapper traps?**
**Answer:** Unboxing `null` throws `NullPointerException`. `Integer` caches -128..127, so `Integer a = 128, b = 128; a == b` is `false`; use `equals()`. `7 / 2` is `3` (integer division); use `7 / 2.0`.

---

## 8. Checked vs unchecked exceptions

**Q: Checked vs unchecked?**
**Answer:** Checked exceptions extend `Exception` but not `RuntimeException` (`IOException`, `SQLException`). The compiler forces you to `try/catch` them or declare `throws`; they're external, recoverable problems. Unchecked exceptions extend `RuntimeException` (`NullPointerException`, `IllegalArgumentException`, `ArrayIndexOutOfBoundsException`, `UnsupportedOperationException`); the compiler doesn't force handling; they usually signal bugs or bad input.

**Q: Two ways to deal with a checked exception?**
**Answer:** Handle it with `try { ... } catch (IOException e) { ... }`, or pass it up with `throws IOException` in the method signature.

**Q: Why does `main` compile without try/catch when setters throw `IllegalArgumentException`?**
**Answer:** It's unchecked, so the compiler doesn't require handling.

**Q: What is `Error`?**
**Answer:** Serious JVM problems (`OutOfMemoryError`, `StackOverflowError`); don't catch them.

---

## 9. Stream API

**Q: What is a Stream? How is it different from a Collection?**
**Answer:** A pipeline that processes data from a source. A collection stores data; a stream stores nothing, doesn't change the source, and can be used only once.

**Q: What are the parts of a pipeline?**
**Answer:** Source (`list.stream()`, `Arrays.stream(arr)`) → zero or more intermediate operations → exactly one terminal operation.

**Q: Intermediate vs terminal operations?**
**Answer:** Intermediate operations return a `Stream` and can be chained: `filter`, `map`, `mapToInt`, `sorted`, `distinct`, `limit`, `skip`, `peek`. Terminal operations return something else and close the stream: `toList`, `count`, `forEach`, `collect`, `sum`, `average`, `min`, `max`, `findFirst`, `anyMatch`, `allMatch`, `reduce`. Tip: look at the return type; `Stream` means intermediate.

**Q: What does "lazy" mean?**
**Answer:** Intermediate operations only build the pipeline; nothing runs until a terminal operation is called. Printing a stream without a terminal shows only `ReferencePipeline$2@...`.

**Q: Can you reuse a stream?**
**Answer:** No. After a terminal operation it's closed; reusing it throws `IllegalStateException`.

**Q: `filter` vs `map`?**
**Answer:** `filter` keeps elements that match a boolean condition and returns the same type (`Stream<Worker>`). `map` converts each element into something else and can change the type (`Stream<Worker>` → `Stream<String>`).

**Q: `map` vs `flatMap`?**
**Answer:** `map` is one element → one element. `flatMap` is one element → a stream, flattened into one stream: `List<List<String>>` → `Stream<String>` with `flatMap(List::stream)`.

**Q: `Human::getFirstName` vs `h -> h.getFirstName()`?**
**Answer:** Same thing. A method reference (`::`) only names the method, with no `()`. A lambda (`->`) calls it, so it needs `()`. Use `::` only when the lambda does nothing but call one method; comparisons or extra math need `->`.

**Q: Why do `max()`, `min()`, `findFirst()` return `Optional`?**
**Answer:** The stream may be empty. `Optional` makes "no result" explicit instead of `null`, helping avoid `NullPointerException`. Use `orElse`, `ifPresent`, `map`; avoid `get()` without checking. `average()` returns `OptionalDouble` (`getAsDouble()`).

**Q: `toList()` vs `collect(Collectors.toList())`?**
**Answer:** `toList()` (Java 16+) returns an unmodifiable list: good when you only read it. `Collectors.toList()` returns a mutable list (an ArrayList in practice): use it when you need add/remove/sort.

**Q: How do you both print and count the results?**
**Answer:** A stream has one terminal operation, so `forEach(...).count()` doesn't compile (`forEach` returns `void`). Collect once with `toList()`, then use `forEach` and `size()` on the list.

**Q: `forEach` vs `peek`?**
**Answer:** `forEach` is terminal and returns nothing. `peek` is intermediate, for debugging only; it may not run (e.g. `count()` can skip it).

**Q: Why use `mapToInt` / `mapToDouble`?**
**Answer:** They give a primitive stream with `sum()`, `average()`, `max()`, and avoid boxing.

**Q: What does `Collectors.groupingBy` return?**
**Answer:** A `Map<Key, List<T>>`. With a second collector it can count or map each group: `groupingBy(Student::getGrade, Collectors.counting())`. Add `TreeMap::new` for sorted keys.

**Q: Parallel streams?**
**Answer:** `parallelStream()` splits the work across CPU threads. It's useful only for large, CPU-heavy work. Avoid it for small lists, I/O, shared mutable state, or when order matters; it's often slower.

**Q: Stream vs for-loop?**
**Answer:** A loop is often slightly faster, but usually it doesn't matter. Use streams for readable filter/map/group pipelines. Use loops when you need `break`/`continue`, an index, to change local variables (lambdas can't), checked exceptions, or maximum performance.

**Q: Can a lambda throw a checked exception?**
**Answer:** Not directly in standard stream methods (`map(f -> Files.readString(f))` doesn't compile); you must catch it inside the lambda. That's a reason to use a loop.

### Coding examples (HR data)
```java
// Names of workers earning more than 15/hour
workers.stream().filter(w -> w.moneyPerHour() > 15).map(Human::getFirstName).toList();

// Count
long n = workers.stream().filter(w -> w.moneyPerHour() > 15).count();

// Top 3 by money per hour
workers.stream().sorted(Comparator.comparing(Worker::moneyPerHour).reversed())
       .limit(3).map(Human::getFirstName).toList();

// Average grade
students.stream().mapToInt(Student::getGrade).average().orElse(0);

// Total weekly salary
workers.stream().mapToDouble(Worker::getWeekSalary).sum();

// Best student
students.stream().max(Comparator.comparing(Student::getGrade)).map(Human::getFirstName).orElse("none");

// Any / all
students.stream().anyMatch(s -> s.getGrade() == 1);
workers.stream().allMatch(w -> w.getWeekSalary() > 200);

// Count per grade
students.stream().collect(Collectors.groupingBy(Student::getGrade, Collectors.counting()));

// Unique last names, joined
humans.stream().map(Human::getLastName).distinct().collect(Collectors.joining(", "));

// Sort by first name then last name, without changing the original list
humans.stream().sorted(Comparator.comparing(Human::getFirstName).thenComparing(Human::getLastName)).toList();
```

---

## 10. Framework Day 1: TestNG suites, `-D`, config file I/O, exceptions in practice

**Q: How is a TestNG run structured?**
**Answer:** Suite (one xml file) > `<test>` group > class > `@Test` method. `@BeforeSuite`/`@AfterSuite` run once per suite, `@BeforeTest`/`@AfterTest` once per `<test>` group in the xml, `@BeforeClass`/`@AfterClass` once per class, `@BeforeMethod`/`@AfterMethod` around every `@Test`.

**Q: How do you run only one suite / class / method?**
**Answer:** Name suite files by purpose (`suites/smoke.xml`, `suites/regression.xml`), make the pom use `<suiteXmlFile>${suite}</suiteXmlFile>`, then `mvn test -Dsuite=suites/smoke.xml`. One class: `mvn test -Dtest=SmokeTest`; one method: `-Dtest=LifeCycleTest#testA`. `-Dtest` ignores the xml, so annotations in classes that aren't loaded don't run.

**Q: What does `-D` mean?**
**Answer:** Define a system property from the command line: `-Dkey=value`. Maven uses it for `${key}` in the pom; Java code reads it with `System.getProperty("key")`. In `ConfigReader` it overrides the file value (`-Dbrowser=firefox`), so CI can change settings without editing files.

**Q: `FileInputStream` vs `BufferedInputStream`?**
**Answer:** `FileInputStream` opens the file and reads bytes from disk (throws checked `FileNotFoundException` if missing). `BufferedInputStream` wraps any `InputStream` and reads in 8 KB chunks, so there are fewer disk reads. Without the buffer the result is the same, only slower for big files or byte-by-byte reads. Constructing them doesn't read data; reading starts at `props.load(in)`.

**Q: Why can't `BufferedInputStream` open a file by itself?**
**Answer:** It only takes another `InputStream`: the source (file, socket, byte array) and the feature (buffering) are separate classes. Wrapping an object to add behaviour is the **Decorator pattern**.

**Q: What does try-with-resources do?**
**Answer:** Resources declared in `try ( ... )` are closed automatically at the end of the block, even when an exception is thrown.

**Q: Why is `ConfigException` checked but a missing key unchecked?**
**Answer:** A missing or unreadable config file is an environment problem, so callers are forced to handle it (`extends Exception`, `throws ConfigException`). A missing key is a programmer typo, so it's an `IllegalArgumentException` (`RuntimeException`); fix the code, don't catch it.

**Q: Why pass the cause (`e`) into `ConfigException` and call `super(message, cause)`?**
**Answer:** So the stack trace keeps the original `FileNotFoundException`. An empty constructor compiles but loses both message and cause (`getMessage()` returns `null`).

**Q: Checked exception at compile time: has the error happened?**
**Answer:** No. The compiler only sees that it *might* happen and refuses to build until there's a `try/catch` or `throws`. Unchecked code compiles; it crashes at runtime only if that line actually fails and nobody catches it.

**Q: Why is the `ConfigReader` constructor `private`?**
**Answer:** It's a utility class with only static members; a private constructor stops anyone from creating instances.

### Review questions (with answers)
1. Which annotation runs once per `<test>` tag in the suite xml?
**Answer:** `@BeforeTest` / `@AfterTest`. It's tied to the `<test>` tag in the xml, not to `@Test` methods.

2. `mvn test -Dtest=SmokeTest`: does `@BeforeTest` in `LifeCycleTest` run? Why?
**Answer:** No. `-Dtest` ignores the suite xml and only loads `SmokeTest`; annotations run only if their class is part of the run.

3. Write the try-with-resources line that opens `fileName` with a buffer.
**Answer:** `try (InputStream in = new BufferedInputStream(new FileInputStream(fileName))) { props.load(in); }`

4. Is `class MyEx extends RuntimeException` checked or unchecked? Does a method throwing it need `throws`?
**Answer:** Unchecked; `throws` is optional.

5. What is lost if a custom exception's constructor doesn't call `super(message, cause)`?
**Answer:** The message (`getMessage()` is `null`) and the original cause in the stack trace.

6. Where must unit tests live in a Maven project, and why can't they go in `src/main/java`?
**Answer:** In `src/test/java`. TestNG has `<scope>test</scope>`, so code in `src/main` can't see it ("package org.testng does not exist"). Files outside `src/` are not compiled at all.

7. Why is `assertThrows(Exception.class, ...)` a weak test?
**Answer:** Any exception matches, even a `NullPointerException` from a bug. Assert the specific type (`ConfigException.class`).

8. How do you read `readsValuesFromFile:18 expected [0] but found [10]`?
**Answer:** Method `readsValuesFromFile`, line 18: the test expected 0 but the real value was 10. Either the expected value or the code is wrong.

9. Where are the TestNG/Surefire reports after `mvn test`?
**Answer:** `target/surefire-reports/`: `emailable-report.html` (summary), `index.html` (details and stack traces), `TestSuite.txt` (text), `testng-results.xml` (for CI). `mvn clean` deletes them.

10. `@BeforeClass` vs `@BeforeMethod` for loading config?
**Answer:** `@BeforeClass` runs once per class; config is read-only and shared, so once is enough. Use `@BeforeMethod` when each test needs a fresh state (new browser, new test data).

11. Why give `ConfigReader` a `private` constructor and only `static` methods?
**Answer:** It's a utility class: one shared config for the whole run, called as `ConfigReader.getString(...)`, and nobody should create instances.

12. What does `-Dbrowser=firefox` change, and in which order does `getString` look up a key?
**Answer:** It sets a system property. `getString` checks `System.getProperty(key)` first, then the file, then throws `IllegalArgumentException`.

13. What does `assertThrows(ConfigException.class, () -> ConfigReader.load("khong-co.properties"))` do, and why the lambda?
**Answer:** It runs the lambda inside its own try/catch and passes only if `ConfigException` (or a subclass) is thrown; it fails if nothing or a different exception is thrown. Without the lambda, `load()` would run immediately and the exception would escape before `assertThrows` could catch it.

14. Same assert, but the file exists: pass or fail?
**Answer:** Fail: "expected ConfigException but nothing was thrown".

15. What is a lambda?
**Answer:** A block of code passed as a value, to be run later by someone else: `() -> ...` takes no parameter, `w -> ...` takes one. `filter` runs it per element; `assertThrows` runs it inside try/catch.

16. In `getString`, what happens if you read the file first and `System.getProperty` second?
**Answer:** The file always has `browser=chrome`, so the method returns before checking `-D`, and `-Dbrowser=firefox` never takes effect. Command-line values must be checked first to override the file.

---

## 11. Framework Day 1: `abstract BaseTest` and exception propagation

**Q: What is `BaseTest` for?**
**Answer:** It's the parent of all test classes. Shared setup/teardown (load config once in `@BeforeSuite`; later `BaseApiTest` sets RestAssured `baseURI`/token, `BaseUiTest` opens/closes the browser) is written once and inherited with `extends`. OOP: inheritance (reuse) and abstraction (tests focus on testing).

**Q: Why is `BaseTest` `abstract` when it has no abstract methods?**
**Answer:** It has no tests of its own and shouldn't be instantiated; `abstract` blocks `new BaseTest()` and makes the intent clear.

**Q: Why must `BaseTest` live in `src/test/java`?**
**Answer:** It uses TestNG annotations, and TestNG is `<scope>test</scope>`, so `src/main` can't see it.

**Q: Does an `import` make a class inherit setup?**
**Answer:** No. `import` only lets the compiler find the class name. Only `extends BaseTest` makes TestNG run the inherited `@BeforeSuite`. Without it, `getString` threw "Missing config key: apiBaseUrl".

**Q: `load()` already says `throws ConfigException`. Why must `setup()` handle it again?**
**Answer:** `throws` doesn't handle anything; it passes the duty to the caller. Every method that calls `load()` directly must choose: `catch` (stop it here) or `throws` (pass it up). Callers of `getString()` need nothing, because `getString` doesn't throw a checked exception.

**Q: In `@BeforeSuite`, `throws` or `try/catch` for a config error?**
**Answer:** `throws`. TestNG reports a configuration failure and skips the tests; catching it would let tests run without config and fail confusingly.

### Review questions (with answers)
17. If `setup()` has neither `throws` nor `try/catch` around `load()`, what happens?
**Answer:** Compile error: "unreported exception ConfigException; must be caught or declared to be thrown".

18. If `ConfigException` extended `RuntimeException`, would `setup()` need `throws`?
**Answer:** No; unchecked exceptions don't need `throws` or `try/catch`.

19. Why did `ConfigReaderTest` pass while `SmokeTest.configIsLoaded` failed in the same run?
**Answer:** `ConfigReaderTest` loads config itself in `@BeforeClass`, but it runs in the Unit group after the Smoke group. `SmokeTest` didn't extend `BaseTest`, so nothing had loaded config yet.

20. How many times does an inherited `@BeforeSuite` run if 5 test classes extend `BaseTest`?
**Answer:** Once per suite (verified earlier: an inherited `@BeforeSuite` printed once).

21. Why put suite setup only in `BaseTest` instead of in each test class?
**Answer:** One place to change, no duplication, and the order is guaranteed (several `@BeforeSuite` methods in different classes have no guaranteed order).

22. `assertEquals(url, "https://...")` vs `assertTrue(url.startsWith("https://"))`?
**Answer:** `assertEquals` is stricter (exact value) and shows expected vs actual on failure; `assertTrue` only says "expected true but was false".

---

## 12. Framework Day 1: `PriceParse` (String, parsing, unchecked wrapping)

**Q: Why can't you write `double price = text.trim().replace("$", "");`?**
**Answer:** `trim()` and `replace()` return a `String`. A String can't be cast to `double`; you must parse it with `Double.parseDouble(...)`. Casting only works between numeric primitives (`int` ↔ `double`) or between parent and child classes.

**Q: Are Strings mutable?**
**Answer:** No, they're immutable. `s.trim()` returns a new String; you must assign it (`s = s.trim()`), otherwise the result is lost.

**Q: `replace("$", "")` or `substring(1)` to drop the dollar sign?**
**Answer:** `replace` is safer: it works whether or not the `$` is present. `substring(1)` would cut the first digit of `"29.99"`.

**Q: Why check `null` before `isBlank()`?**
**Answer:** Calling any method on `null` throws `NullPointerException`. Put the `null` check first, or combine them as `text == null || text.isBlank()`; `||` short-circuits, so `isBlank()` never runs on `null`.

**Q: Why no `else` after a guard that throws?**
**Answer:** `throw` ends the method, so code after the guard only runs for valid input. A variable declared inside `else { }` also dies at the `}` (scope), which caused the bug of parsing the raw `text` instead of the cleaned `price`.

**Q: `NumberFormatException` is already unchecked. Why wrap it in `IllegalArgumentException`?**
**Answer:** The caller gets one documented exception type with a clear message ("Invalid price: abc"), and the original is kept as the cause. (`NumberFormatException` is actually a subclass of `IllegalArgumentException`.)

**Q: Should `parse()` use the Stream API?**
**Answer:** No; it works on one String. Streams are for collections. Later: `priceTexts.stream().map(PriceParse::parse).toList()` applies it to every price on the page.

### Review questions (with answers)
23. What does `" $7.99 ".replace("$", "")` return?
**Answer:** `" 7.99 "`: the spaces are still there, so `trim()` is also needed.

24. Does `parse()` need a final `return 0;`?
**Answer:** No. Every path ends in a `return` (try) or a `throw` (guard and catch), so the compiler is satisfied.

25. Why is `PriceParse` in `src/main` but `PriceParserTest` in `src/test`?
**Answer:** `PriceParse` is framework code without TestNG; the test uses TestNG, which is test-scoped.

26. Why compare doubles with `assertEquals(actual, expected, 0.001)`?
**Answer:** Binary floating point can't store most decimals exactly (`0.1 + 0.2` = `0.30000000000000004`), so you compare within a small tolerance.

---

## 13. Framework Day 2: first API test, RestAssured, Allure, debugging

**Q: What does `given().when().get("/ping").then().statusCode(201)` do?**
**Answer:** `given()` sets up the request (headers, params, body), `when()` sends it (`get` + path, appended to `RestAssured.baseURI`), `then()` checks the response. `statusCode(201)` is the assertion: the test fails if the code differs. It's one statement chained with dots and one `;`.

**Q: Why does `/ping` return 201 and not 200?**
**Answer:** That's how Restful Booker is built (verified live). Expected values come from the real API or its spec, never from guessing; and never "fix" a red test by changing the expected value without checking.

**Q: Is a test without an assert useful?**
**Answer:** No. An empty `@Test` always passes (false green). Every test needs at least one assertion; in review, check that each test can fail (e.g. change 201 to 200 and watch it go red).

**Q: Are `RestAssured.baseURI` and filters per class?**
**Answer:** No, they're static fields, so they're global for the whole JVM run. `@BeforeClass` in `BaseApiTest` re-assigns the same value for every API class, which is harmless. Use `replaceFiltersWith` (not `filters`) so the Allure filter isn't added again per class. For several APIs or parallel runs, use a `RequestSpecification` per class instead of global state.

**Q: Why don't `setUpRestAssured()` and `@Test` methods use `static` or `return`?**
**Answer:** They're `void` because they change state or assert instead of computing a value. `static` belongs where the field is declared (inside RestAssured), not where it's used. TestNG creates an object of the test class and calls the annotated methods on it, so they're instance methods.

**Q: How do you see the HTTP request and response?**
**Answer:** Console: `RestAssured.enableLoggingOfRequestAndResponseIfValidationFails()` (or `log().all()`). Report: the Allure filter `AllureRestAssured` attaches the request and response to each test; `allure serve target/allure-results` opens the report. Surefire/TestNG reports only show pass/fail and the stack trace.

**Q: Unit test vs API test?**
**Answer:** A unit test checks your own code in isolation, with no network (`ConfigReaderTest`, `PriceParserTest`). An API test calls a real external service over HTTP (`HealthCheckTest`), so it is slower and can fail because of the network.

**Q: How do you debug a test step by step in VS Code?**
**Answer:** Set a breakpoint, then right-click the test → Debug Test. When paused: F10 step over, F11 step into, Shift+F11 step out, F5 continue; watch values in Variables/Watch. On a Mac use fn+F10 if the F keys control the volume.

### Review questions (with answers)
27. A suite xml lists `framework.api.HealthCheckTest` but the class moved to `framework.unit`. What happens?
**Answer:** "Cannot find class in classpath", TestNG runs 0 tests, so no reports or Allure results are written.

28. Why does `get()` with no path return 200?
**Answer:** It calls the base URL root (the home page), not `/ping`.

29. Where are the Allure raw results, and why there?
**Answer:** `target/allure-results` (set in `src/test/resources/allure.properties`), so `mvn clean` wipes them and git ignores them.

30. Why put the logging and Allure filter in `BaseApiTest` and not in each test?
**Answer:** One place to change; every API test inherits it automatically.

## 14. Framework Day 2: POST create booking, JSON body, matchers, package structure

**What happened (real errors, in order)**
| Error | Cause | Fix |
|---|---|---|
| `Suite file .../regression.xml is not a valid file` | `pom.xml` default `<suite>` pointed at a renamed file | point `<suite>` to `suites/framework.xml` |
| No ▶ Run button | file in `src/test/` instead of `src/test/java/` | Maven only compiles `src/test/java` |
| `cannot find symbol @Test` | missing `import org.testng.annotations.Test` | add import |
| 500 Internal Server Error | POST without `Content-Type` and body | `.contentType(ContentType.JSON).body(json)` |
| 400 Bad Request (x3) | broken JSON: missing `\"`, `\b` (= backspace escape), `true\"` | text block `"""` |
| `hasSize` would fail | `bookingid` is a number, not a list | `greaterThan(0)` |
| `no JSON path engine is on the classpath` | RestAssured 7 moved JSON path to a separate jar | add `json-path-gpath` |

**Q&A**
- **Must tests be in a package like `framework.api`?** No. Maven only requires `src/test/java`. Packages are a team convention: easier to find files, run groups, separate layers. Classes in the default package can't be imported.
- **main vs test?** `src/main` = reusable framework code without test libraries; `src/test` = tests and anything using TestNG (base classes, listeners). TestNG is `scope=test`, so `src/main` can't see it. jitsi-meet-torture keeps everything in `src/test`; both are valid.
- **400 vs 500?** 4xx = the client sent something wrong (bad JSON → 400, no token → 403, not found → 404). 5xx = the server failed. Restful Booker answers 500 even for some client mistakes (missing Content-Type), which is itself a bug worth reporting.
- **What is a Hamcrest matcher?** An object that checks a value against a condition and describes the mismatch: `equalTo`, `notNullValue`, `greaterThan`, `hasSize`, `hasItem`. Cheat sheet: `exercises/hamcrest-matchers.md`.
- **RestAssured vs Stream API?** Both are fluent interfaces (each method returns an object to chain). Stream is a lazy data pipeline; RestAssured is a Builder + BDD DSL whose type changes per stage (`RequestSpecification` → `Response` → `ValidatableResponse`). The HTTP request is sent at `post()` / `get()`.
- **How to validate a server-generated id?** Check type/range (`notNullValue`, `greaterThan(0)`), then use it (GET by id → 200). Never `equalTo(<fixed id>)`.
- **Why text block for JSON?** No `\"` escaping, so no broken JSON; reads like Postman.

**Review questions (answers)**
1. Why does `-Dtest=X` work even if the suite xml is broken? → `-Dtest` ignores the xml and picks the class directly.
2. What is `\b` inside a Java String? → backspace escape character.
3. Does `true` in JSON have quotes? → No; `true`/`false`/numbers have no quotes, only strings do.
4. Which line actually sends the HTTP request? → `.post("/booking")` (the HTTP method call).
5. Why is "status 200" alone not enough for create? → The server could return 200 but save wrong or nothing; you must GET it back and compare fields.
6. When upgrading a library, what can break? → breaking changes (here: JSON path moved to a separate jar); read release notes and the error message.

**int vs Integer (asked while writing API-05)**
- **Why `Integer totalprice` and not `int`?** Either works: `.formatted(Object...)` and `equalTo(T)` autobox `int` → `Integer`, and the JSON parser returns `Integer`. Default to primitives for test data; use wrappers when the value can be null (optional POJO field, negative test with `null`), or inside collections/generics (`List<Integer>`).
- **Trap:** `long price = 111; equalTo(price)` fails against JSON `111`, because `Long(111).equals(Integer(111))` is false. Match the type the JSON parser produces.
- **`Integer a = 100, b = 100; a == b`?** true (Integer cache -128..127, same object). **With 1000?** false (two objects, `==` compares references). `a.equals(b)` is true in both. Always use `equals` for wrappers; unboxing a null wrapper throws `NullPointerException`.

## 15. Framework Day 2: DELETE chain, auth token, suite by package, logging

**What happened (real errors)**
| Error | Cause | Fix |
|---|---|---|
| `Unnamed path parameter cannot be null` | `Integer bookingid = ...` created a NEW local variable; field `bookingId` stayed null | assign the field: `this.bookingId = ...` |
| `Skipped: 1` | `dependsOnMethods` target failed | expected TestNG behaviour |
| DELETE → 403 | no auth | Basic auth or `Cookie: token=...` |
| `Missing config key: username` | key not in config.properties and no `-D` | add key / pass `-Dpassword=...` |
| `"username":admin` broken JSON | `%s` without quotes | `"%s"` for Strings |
| `JSON path toke doesn't match` | typo in path → null | `"token"` |
| `given()` cannot be found | `import io.restassured.RestAssured.*` (no `static`) | `import static ...RestAssured.*` |
| `illegal start of expression` | `private` on a local variable | access modifiers only on fields/methods |
| suite ran 0 tests, build green | `<packages name=...>` instead of `<package name=...>` (TestNG ignores unknown tags) | `<package name="api"/>`; always check `Tests run: N` |
| `Duplicated tag: 'properties'` | pasted the block twice in pom.xml | one `<properties>` only |

**Q&A**
- **dependsOnMethods vs priority?** priority only orders; dependsOnMethods skips B when A fails. Prefer independent tests; a chain needs shared state in a class field and can't run one test alone or in parallel.
- **`@BeforeMethod` + dependsOnMethods?** Don't mix: BeforeMethod makes a new booking per test, so the chain's id changes.
- **Why `Integer bookingId = null` helped?** null fails loudly; `int` defaults to 0 and would silently GET `/booking/0` → 404 → false pass.
- **Auth types?** API key header (`x-api-key`), Bearer/JWT (`Authorization: Bearer`), Cookie token (Restful Booker), Basic auth, OAuth2 client credentials (client_id + client_secret → token), HMAC signature with a secret. Key = app name, secret = app password, token = temporary ticket.
- **Secrets in a framework?** Never in Git or logs; env vars / CI secrets; `-D` overrides config; mask headers in logs.
- **Why does `ConfigReader` read `-D` first?** File = defaults, command line overrides: secrets in CI, other environments, headless, one-off runs, without editing files.
- **Wrong password returns 200 — what do you do?** Test the current behaviour (200 + `reason` + NO token), comment the bug with a ticket id, report it. The real safety check is "no token".
- **`time(lessThan(3000L))`?** response time in ms, `long` (hence `L`); a loose SLA check, not a performance test; can be flaky on shared servers.
- **`log().all()` where?** `given()` → request, `then()` → response, not `when()`. `then().log().ifValidationFails()` keeps output clean. Global: logging filters in `replaceFiltersWith(...)` together with the Allure filter.
- **`<classes>` vs `<packages>` in suite xml?** classes = hand-picked (easy to forget new ones); packages = every class in the package automatically.

**Review questions (answers)**
1. What does `import static` import? → static members (methods/fields), so you can call `given()` without the class name.
2. Can a local variable be `private`? → No, compile error.
3. DELETE on Restful Booker returns? → 201 (bug, should be 200/204); without auth 403; second delete 405.
4. Why is a suite with 0 tests dangerous? → green build, nothing tested.
5. Why put the logging filters in the same `replaceFiltersWith` call? → each call replaces all filters, a second call removes the Allure filter.

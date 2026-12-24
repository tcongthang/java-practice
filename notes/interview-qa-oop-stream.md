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

### Self-check
1. Which annotation runs once per `<test>` tag in the suite xml?
2. `mvn test -Dtest=SmokeTest`: does `@BeforeTest` in `LifeCycleTest` run? Why?
3. Write the try-with-resources line that opens `fileName` with a buffer.
4. Is `class MyEx extends RuntimeException` checked or unchecked? Does a method throwing it need `throws`?
5. What is lost if a custom exception's constructor doesn't call `super(message, cause)`?

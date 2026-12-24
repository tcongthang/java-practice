# Java OOP – Interview Prep

Questions and short answers collected while practicing (GSM / Battery / Display exercise).

---

## 1. Class, object, type

**Q: What is a class?**
A class is a blueprint (bản thiết kế) that defines the fields (data) and methods (behavior) of objects.

**Q: What is an object?**
An object is an instance of a class, created with `new`. One class can create many objects, each with its own field values.

**Q: Class vs object?**
`Battery` is the class (the design). `new Battery()` is an object (a real thing built from the design). Writing a class creates no object.

**Q: Is `String` / `Battery` a class, a type, or an object?**
Both a class and a type. Every class defines a type. They are not objects — the objects are what you create from them.

```java
Battery b = new Battery();
// Battery        -> class / type
// new Battery()  -> object (instance)
// b              -> variable that refers to the object
```

**Q: What is an instance?**
One object made from a class. "`b` is an instance of `Battery`."

**Q: Where do types in Java come from?**
| Source | Examples |
|---|---|
| 8 primitive types | `int`, `double`, `boolean` |
| Java library classes | `String`, `Integer`, `ArrayList` |
| Classes you write | `GSM`, `Battery`, `Display` |

Every class you write becomes a new type.

---

## 2. Primitives vs reference types

**Q: How many primitive types are there?**
8: `byte`, `short`, `int`, `long`, `float`, `double`, `char`, `boolean`.

**Q: Primitive vs reference type?**
- Primitive: lowercase, holds the value directly, cannot be `null`, has no methods.
- Reference: any class (`String`, `Integer`, `Battery`). The variable holds a reference to an object, can be `null`, has methods.

**Q: Is `String` a primitive?**
No. It is a class (`java.lang.String`) → reference type. Capitalized, has methods like `.length()`.

**Q: Why `String` and not `string`?**
Java is case-sensitive. `String` is a class, and class names start with a capital letter. `string` does not exist → `cannot find symbol`.

**Q: `'A'` vs `"A"`?**
`'A'` is a `char` (primitive, one character). `"A"` is a `String` (class, any length).

**Q: What are wrapper classes?**
Class versions of primitives: `Integer`, `Double`, `Boolean`, `Character`, `Long`, ... Used when you need an object — e.g. `ArrayList<Integer>` (not `ArrayList<int>`), or when a value must be able to be `null`.

**Q: Optional number field that can be "unknown" – `double` or `Double`?**
`Double`. A `double` defaults to `0.0` and cannot be `null`, so it cannot express "unknown". (Price `0` = free; price `null` = unknown.)

**Q: Default values of fields?**
| Type | Default |
|---|---|
| `int`, `long`, `short`, `byte` | `0` |
| `double`, `float` | `0.0` |
| `boolean` | `false` |
| `char` | `'\u0000'` |
| any class (`String`, `Battery`, `Double`) | `null` |

Local variables (inside a method) get no default — you must assign before use.

**Q: `7 / 2` vs `7 / 2.0`?**
`3` (integer division, decimal dropped) vs `3.5`.

**Q: `int x = 3.9;`?**
Compile error (possible data loss). `(int) 3.9` gives `3` (truncated, not rounded). `double d = 5;` is fine (widening, no loss).

**Q: What is overflow?**
`Integer.MAX_VALUE + 1` wraps to `-2147483648` with no warning. Use `long` for big numbers.

**Q: `==` vs `.equals()`?**
`==` checks if two references point to the same object. `.equals()` checks if the contents are equal. Compare `String`s with `.equals()`. For primitives, `==` compares values (correct).

**Q: Money – `double`?**
OK for learning. Real apps use `BigDecimal` because `0.1 + 0.2` = `0.30000000000000004` with `double`.

---

## 3. Fields and composition

**Q: How do you define characteristics of a class?**
Fields: `type name;` e.g. `String model;`, `Double price;`.

**Q: How can a class hold an instance of another class?**
Declare a field whose type is that class, then assign an object to it.

```java
public class GSM {
    Battery battery;   // GSM "has a" Battery
    Display display;
}
gsm.battery = new Battery();
System.out.println(gsm.battery.model);  // one dot per level
```

**Q: Is-a vs has-a?**
- Is-a = inheritance: `Smartphone extends GSM`.
- Has-a = composition: `GSM` has a `Battery` field.

**Q: What happens if you use a field that was never assigned?**
A class-type field is `null`. Calling `gsm.battery.model` when `battery` is `null` → `NullPointerException`.

**Q: What is a nested class? Is it a subclass?**
A class declared inside another class. It is **not** a subclass — a subclass uses `extends`. From outside it is referred to as `Phone.Battery`. It compiles to `Phone$Battery.class`.

**Q: When nested vs separate file?**
Nested if it only makes sense inside the outer class. Separate file (more common) if other classes use it too.

---

## 4. `static`

**Q: What does `static` mean?**
Belongs to the class, not to each object. One shared copy for all objects. Usable without `new`.

**Q: Why is `main` static?**
When the program starts no object exists yet, so the JVM must be able to call `main` without creating an object.

**Q: Can an object use static members?**
Yes (`p.count` works) but write `Phone.count` – clearer.

**Q: Can a static method use instance fields?**
Not directly – there is no `this` in static code. Error: "non-static variable cannot be referenced from a static context". Create an object first: `Phone p = new Phone(); p.model = ...`.

**Q: Why does a nested class need `static` to be created in `main`?**
A non-static nested (inner) class must belong to an existing outer object. `main` has no outer object, so `new Battery()` fails. `static` makes it independent. Top-level classes (own file) must not be `static`.

**Q: Common mistake?**
`static String model;` → every phone shares one model. Change one, all change.

| static | non-static |
|---|---|
| belongs to class, one shared copy | belongs to each object |
| use without `new` | need an object first |
| `main`, constants, counters | `model`, `price`, `owner` |

---

## 5. Constructors

**Q: What is a constructor?**
A special method that runs on `new`. Same name as the class, **no return type** (not even `void`). Sets initial field values.

**Q: Is it like Python's `__init__`?**
Same job. Differences:
| | Python `__init__` | Java constructor |
|---|---|---|
| Name | `__init__` | class name |
| Current object | `self` (explicit parameter) | `this` (implicit) |
| Fields | created on assignment | must be declared first |
| Types | not written | required |
| Multiple | one (use default args) | many (overloading) |

**Q: Default constructor?**
If you write none, Java provides an empty one. Once you write any constructor, it disappears.

**Q: How to make some fields mandatory?**
Every constructor takes them as parameters, and do not write an empty constructor. Then `new GSM()` fails to compile.

**Q: What is constructor overloading?**
Several constructors with different parameter lists. Java picks by argument **types and order**, not names – so `(String model, String owner)` and `(String model, String manufacturer)` clash.

**Q: What does `this(...)` do?**
Calls another constructor of the same class. Must be the **first line**. Used to avoid duplicate code:

```java
public Book(String title, String author, Integer pages) {
    this.title = title; this.author = author; this.pages = pages;
}
public Book(String title, String author) {
    this(title, author, null);   // unknown -> null
}
```

**Q: What does `this.model = model` mean?**
Left side = the field of this object, right side = the parameter.

**Q: What happens if you add `void` to a constructor?**
It becomes a normal method, not a constructor.

---

## 6. Methods and return types

**Q: Does a class have a return type?**
No. Methods have return types; a class *is* a type.

**Q: Can a method return a class type?**
Yes:
```java
Battery getBattery() { return battery; }
void setBattery(Battery battery) { this.battery = battery; }
```

| | Return type? |
|---|---|
| class | no – it is a type |
| method | yes, or `void` |
| constructor | no, and no `void` |

---

## 7. Most common OOP interview questions

### Basics

**Q: What is OOP?**
A way of organizing code around objects that combine data (fields) and behavior (methods).

**Q: What's the difference between a class and an object?**
A class is the blueprint, like `GSM`. An object is one real thing built from it, like `new GSM()`. One class can make many objects.

**Q: What are the 4 pillars of OOP?**
Encapsulation, Inheritance, Polymorphism and Abstraction. This is the most-asked question of all.

**Q: What is a constructor?**
A special method that runs when you write `new`. It has the same name as the class and no return type. If you write none, Java gives you an empty default one.

**Q: What does `this` mean?**
"This current object." You use it to tell a field apart from a parameter with the same name: `this.model = model`.

### The 4 pillars

**Encapsulation:** hide fields with `private` and give access through methods (getters and setters). For example, a setter can refuse a negative price.

**Inheritance:** a class reuses another class with `extends`. `Smartphone extends GSM` means "a Smartphone **is a** GSM". Java allows only one parent class.

**Polymorphism:** one name, many forms.
- **Overloading:** the same method name with different parameters in one class. Decided at compile time.
- **Overriding:** a child class rewrites a parent's method, marked with `@Override`. Decided at runtime.

**Abstraction:** show what an object does and hide how it does it. You do this with `abstract class` or `interface`.

### Common comparisons

**Q: `abstract class` vs `interface`?**
An abstract class can have fields, constructors and shared code, and a class can extend only one. An interface is a contract of methods, and a class can implement many. Use an abstract class for "is a" with shared code, and an interface for "can do", like `Chargeable`.

**Q: "Is-a" vs "has-a"?**
Is-a is inheritance (`Smartphone extends GSM`). Has-a is composition: `GSM` has a `Battery` field. The GSM exercise is has-a.

**Q: Overloading vs overriding?**
Overloading: same name, different parameters, same class, compile time. Overriding: child rewrites parent's method, `@Override`, runtime. Asked very often.

**Q: `==` vs `.equals()`?**
`==` checks whether two variables are the same object. `.equals()` checks whether their contents are equal.

**Q: What does `static` mean?**
It belongs to the class, not to each object. All objects share one copy. That's why `main` is static: it runs before any object exists.

**Q: What does `final` mean?**
On a variable, the value can't change. On a method, it can't be overridden. On a class, it can't be extended. `String` is final.

### Access modifiers

**Q: What do `private`, default, `protected` and `public` mean?**

| Modifier | Who can access it |
|---|---|
| `private` | Only the same class |
| default (no word) | The same package |
| `protected` | The same package, plus child classes |
| `public` | Everyone |

### More advanced

**Q: What does `super` do?**
It calls the parent class: `super(...)` calls the parent's constructor, and `super.method()` calls the parent's version of a method.

**Q: Why doesn't Java allow multiple inheritance of classes?**
To avoid confusion when two parents have the same method (the "diamond problem"). Interfaces give you a safe alternative.

**Q: What is the `Object` class?**
The parent of every class in Java. That's why every object has `toString()`, `equals()` and `hashCode()`.

**Q: Why override `toString()`?**
So that `System.out.println(phone)` prints something readable instead of something like `GSM@1b6d3586`.

---

## 8. `toString()` and `@Override` (task 4)

**Q: Where does `toString()` come from if I never wrote it?**
Every class silently `extends Object`, and `Object` has `toString()`. So every object already has one. The default prints `ClassName@hashcode`, e.g. `GSM@15db9742`.

**Q: When is `toString()` called automatically?**
`System.out.println(obj)` and string concatenation (`"Phone: " + obj`) both call `obj.toString()` for you. Like Python's `__str__` with `print(obj)`.

**Q: Print vs return – `logGSM` vs `toString()`?**
`logGSM` is `void` and **prints**. `toString()` **returns** a `String` and prints nothing; the caller decides what to do with it (print, log, save). Returning is more reusable.

**Q: Why can't I just change `logGSM` to return a String instead?**
Java only calls a method automatically if it has exactly the inherited signature: `public String toString()`, no parameters, not `static`. Any other name is just a normal method.

**Q: Why does `toString()` use `model` but `logGSM` uses `gsm.model`?**
`toString()` is an instance method, so it runs inside one object and `model` means `this.model`. `logGSM` is `static`: there is no `this`, so the object must be passed in as a parameter.

**Q: What does `@Override` do? Is it required?**
It tells the compiler "this method overrides a parent method – check it". Not required, but it turns a silent bug into a compile error: if you type `tostring()`, without `@Override` Java creates a new method and `println` still shows `GSM@...`; with `@Override` you get *"method does not override or implement a method from a supertype"*.

**Q: Why must the override be `public`?**
An override cannot be more restrictive than the parent method. `Object.toString()` is `public`, so yours must be too ("attempting to assign weaker access privileges").

**Q: `"Price: " + price` when `price` is `null` – crash?**
No. Concatenation turns `null` into the text `"null"`. But `battery.model` when `battery` is `null` → `NullPointerException`, because you call through a null reference. That's why only `battery` and `display` need `if (... != null)`.

**Q: `StringBuilder` vs `+`?**
`String` is immutable: each `+` in a loop creates a new String object. `StringBuilder` is one mutable buffer you `.append()` to, then call `.toString()` once. Use it when building a string in many steps or in a loop. For one short line, `+` is fine (the compiler optimizes it).

**Q: How do you avoid duplicate code between `logGSM` and `toString()`?**
Let one reuse the other: printing method calls `toString()`, so a new field only has to be added in one place.

**Q: `gsm.toString();` alone on a line – what does it print?**
Nothing. It builds and returns the String, and the result is thrown away. You must do something with it, e.g. `System.out.println(gsm.toString());`.

**Q: `System.out.println(gsm)` vs `System.out.println(gsm.toString())`?**
Same output when `gsm` is an object. But if `gsm` is `null`: `println(gsm)` prints `null`, while `gsm.toString()` throws `NullPointerException` (calling a method on null).

**Q: Why can't a static method use `this`?**
`this` = the object in front of the dot (`g1.toString()` → `this` is `g1`). A static method is called on the class (`GSM.logGSM(g1)`), so there is no object and no `this`; the object comes in as a parameter.

**Q: What does `static` mean, in one sentence?**
Belongs to the class: one shared copy, usable any time with or without objects, but it doesn't know any specific object unless you pass one in.

---

## 9. `enum` (task 3)

**Q: What is an enum?**
A type with a fixed list of allowed values: `enum BatteryType { LI_ION, NI_MH, NI_CD }`. A `BatteryType` variable can only hold one of those values (or `null`).

**Q: Why use an enum instead of a `String`?**
With a `String`, any text is accepted (`"lion"`, `"Li-ion "`), and typos only show up at runtime, if ever. With an enum, a wrong name (`BatteryType.LIION`) is a compile error, and the IDE suggests the valid values. It keeps the field holding valid data.

**Q: Must enum values be UPPERCASE? Must they use `_`?**
Neither is required by the compiler; `LiIon` and `LIION` compile. It is a convention: enum values are constants, and Java constants are written UPPER_SNAKE_CASE (`Integer.MAX_VALUE`). What IS required: a valid identifier – no `-`, no spaces, not starting with a digit. So `Li-Ion` is illegal and `LI_ION` is the convention.

**Q: How do you write an enum value in code?**
Enum name + dot + value: `BatteryType.LI_ION`. Writing just `LI_ION` outside the enum is "cannot find symbol".

**Q: What is `BatteryType.LI_ION` really – a String? A number?**
Neither: it is an object, one fixed instance created by Java. You can't `new` an enum. It has `name()` → `"LI_ION"` (also what `toString()`/`println` shows) and `ordinal()` → its position, starting at 0.

**Q: How is an enum saved in a database?**
The database doesn't know Java enums, so it is converted: either the name (`"LI_ION"`, text) or the ordinal (`0`, number). Prefer the name. Ordinals break silently if someone reorders or inserts values. In JPA: `@Enumerated(EnumType.STRING)`; the default is `ORDINAL` – a common interview question.

**Q: Default value of an enum field?**
`null`, because an enum is a reference (object) type, like `String`.

**Q: Can an enum have fields, constructors and methods?**
Yes, e.g. a display label `"Li-Ion"` for each value. The enum constructor is always private; values are listed first, then `;`, then fields.

**Q: Why use `this.batteryType = batteryType;`?**
The parameter has the same name as the field and hides it. Without `this.`, `batteryType = batteryType;` assigns the parameter to itself and the field stays `null`.

**Q: `sb.append(battery.batteryType)` works when the type is `null`, but `battery.batteryType.name()` crashes. Why?**
Passing `null` along is fine (`append` writes `"null"`). Calling a method on `null` (a second dot) throws `NullPointerException`. Also, `name()` was redundant: an enum's default `toString()` already returns its name. Check every level of a chain like `a.b.c()` – a `!= null` check on `a` doesn't protect `b`.

---

## 10. Encapsulation: `private`, getters, setters (task 5)

**Q: What is encapsulation?**
Hide the data, expose methods, and let the class protect its own data. Fields are `private`; other classes read them through getters and change them through setters.

**Q: What does `private` block?**
Access from any other class. `battery.model` in `GSM` → *"model has private access in Battery"*. Code inside the same class (including its `main`) can still use the field: `private` works per class, not per object.

**Q: If a getter just returns the field, why not make the field `public`?**
The class stays in control. A setter can refuse bad values, and the inside can change later (validation, calculated values) without changing the classes that call the method.

**Q: Why are getters and setters not `static`?**
They read or change one specific object's data (`b1.getModel()` vs `b2.getModel()`). A static method has no `this`, so it wouldn't know which object.

**Q: When is `this.` required?**
Only when another variable has the same name as the field. In `setModel(String model)` you must write `this.model = model;` (without `this`, `model = model` assigns the parameter to itself and the field never changes). In a getter there's no clash, so `return model;` = `return this.model;`.

**Q: Why should the constructor call the setters?**
The constructor protects the moment the object is created; `private` + setters protect every change after that. If the constructor writes `this.hoursIdle = hoursIdle` directly, `new Battery("X", -5.0, …)` creates an invalid object. Calling the setter keeps each rule in one place.

**Q: How do you refuse an invalid value?**
`throw new IllegalArgumentException("Hours idle cannot be negative.");` The object is not created / not changed, and the caller gets the message.

**Q: Mandatory vs optional field in a setter?**
Optional (unknown = `null`): allow `null`, check only the value (`if (price != null && price < 0)`). Mandatory: refuse `null` too (`if (model == null || model.isBlank())`).

**Q: `isEmpty()` vs `isBlank()`?**
`"".isEmpty()` → true, `"   ".isEmpty()` → false (3 characters). `isBlank()` is true for both: empty or only whitespace. Use `isBlank()` for "a real name is required".

**Q: Does an enum setter need validation?**
No. A `BatteryType` variable can only hold one of its values or `null`, so there is nothing wrong to refuse. Repeating the list in an `if` breaks *single source of truth* (add `LI_PO` to the enum and forget the `if` → a valid value gets refused). Careful: `null != LI_ION && null != NI_MH && …` is `true`, so such a check also refuses `null`.

**Q: Why can an enum variable be `null` if the enum has only 3 values?**
`null` is not a 4th value; it means "no object". Every reference type (`String`, `Double`, `Battery`, enums) can be `null`; primitives (`double`, `int`) can't. Whether `null` is allowed is the setter's decision.

**Q: Rule of thumb for validation?**
Only check what the type can't guarantee: an enum already limits the values; a `Double` accepts any number, so "no negative hours" needs a check.

---

## 11. Arrays, static fields, access levels (task 6)

**Q: What is an array?**
One variable holding several values of the same type, numbered from 0: `GSM[] phones = { p1, p2, p3 };` → `phones[0]`, `phones[1]`, `phones[2]`. `phones.length` is 3 (no parentheses).

**Q: Two ways to create an array?**
`GSM[] a = new GSM[3];` (3 empty slots, each `null`, then `a[0] = ...`) or `GSM[] a = { p1, p2, p3 };` (created and filled at once).

**Q: Can an array grow?**
No. Its size is fixed when created. `a[3]` on a 3-slot array → `ArrayIndexOutOfBoundsException` at runtime. Use `ArrayList` when the size changes.

**Q: for-each vs indexed for?**
`for (GSM p : phones) { ... }` reads every element, simplest. `for (int i = 0; i < phones.length; i++)` gives you the index `i` (needed to change a slot or know the position). Both adapt to any array size.

**Q: Why use an array + loop instead of separate variables?**
One print line in a loop handles 3 or 100 phones; separate variables need one line each.

**Q: Where do the `Battery` and `Display` objects come from in `new GSM(..., new Battery(...), new Display(...))`?**
They're created first, by the caller (`GSMTest`), then passed in. GSM only stores the references (has-a / composition). No battery → pass `null`, no `new` needed.

**Q: Does Java have named arguments, like `new GSM(model="iPhone 4S", ...)`?**
No. Arguments match parameters by position only. `model="iPhone 4S"` is read as an assignment to the field `model`, which in a static line gives *"non-static variable model cannot be referenced from a static context"*.

**Q: What is a static field like `static GSM iPhone4S = new GSM(...)`?**
A field that belongs to the class: one copy, created once when the class is first loaded (before any `new GSM` you write), read with the class name `GSM.iPhone4S`, no object needed. Its value happens to be an instance of GSM.

**Q: Static vs instance?**
Opposites. Instance field (`model`): each object has its own. Static field (class field): one, shared, belongs to the class.

**Q: `static` vs `public static`?**
Both belong to the class. `static` alone has default (package) access: same package only. `public static` can be read from any package. `static` decides class-or-object; `private` / nothing / `public` decides who can see it.

**Q: Why could `GSMTest` read `iPhone4S` with no access modifier?**
No modifier = package-private. Neither file has a `package` line, so both are in the same default package.

**Q: What does `final` add, e.g. `public static final GSM IPHONE_4S`?**
The field can't be reassigned to another object, so it acts as a shared constant (named in ALL_CAPS by convention).

---

## 12. Choosing field types, the `Call` class (task 7)

**Q: Phone number: `int`, `long` or `String`?**
`String`. You never do math with it, an `int` drops the leading zero (`0901234567` → `901234567`), can't hold `+84…`, and overflows above 2,147,483,647.

**Q: Duration in seconds: `int` or `Integer`?**
`int`. It's a whole number and every call has one, so it never needs to be `null`. Use the wrapper (`Integer`, `Double`) only when "unknown" (`null`) must be possible.

**Q: Date and time: `String` or `LocalDate` / `LocalTime`?**
`String` is simplest but accepts anything (`"abc"`). `LocalDate` / `LocalTime` (`java.time`) only hold valid dates and times and can be compared and calculated. Same idea as enum vs String.

**Q: What does `toString()` do in one sentence?**
It's the format template for how an object looks as text: defined once in the class, used automatically by `println(obj)` and `"text" + obj`.

**Q: Does `toString()` print?**
No, it returns a String. `println` prints. `call.toString();` alone does nothing visible.

**Q: How can a setter be used by the constructor but not by other classes?**
Make it `private`. Code inside the class (the constructor) can still call it; other classes can't. Useful for data that shouldn't change after creation, like a call that already happened.

**Q: What does `'\''` mean in `"date='" + date + '\''`?**
A `char` holding one single quote `'`. Inside a char literal the quote must be escaped with `\`.

---

## 13. `ArrayList`, call history, null checks (tasks 8–10)

**Q: Array vs `ArrayList`?**
An array has a fixed size set at creation (`new GSM[3]`). An `ArrayList` grows and shrinks: `add`, `remove`, `clear`, `size()`, `get(i)`. Use it when you don't know how many items there will be, like calls.

**Q: Why `ArrayList<Call>` and not just `ArrayList`?**
`<Call>` is the type of element (generics). The compiler then only lets you add `Call` objects, and `get()` returns a `Call` with no cast.

**Q: Why initialize the list at the declaration: `private ArrayList<Call> callHistory = new ArrayList<>();`?**
So every GSM starts with an empty list, whichever constructor was used. Without `new`, the field is `null` and the first `add` throws `NullPointerException`.

**Q: Why do you need `import java.util.ArrayList;`?**
`ArrayList` lives in the package `java.util`. Only `java.lang` (String, Integer, Math…) is imported automatically.

**Q: How does `remove(call)` find the call to delete?**
It uses `equals()`. The default `equals()` (from `Object`) means "same object", so a new `Call` with the same values is NOT removed. To compare by values, override `equals()` (and `hashCode()`).

**Q: Why check `call == null` and not `call.getDuration() == null`?**
`getDuration()` returns an `int`, and an `int` can never be `null` (compile error). And if `call` itself is `null`, calling `call.getDuration()` already crashes. Check the object first. Each class checks its own data: `Call` checks the duration, `GSM` checks that it got a call.

**Q: Why divide by `60.0` and not `60`?**
`int / int` is integer division: `210 / 60` = `3` (decimals dropped). `210 / 60.0` = `3.5`.

**Q: What's the danger of `getCallHistory()` returning the real list?**
Another class can do `gsm.getCallHistory().clear()` and change the GSM's data without going through its methods (an encapsulation leak). Fix: `return Collections.unmodifiableList(callHistory);` (a read-only view).

---

## 14. Inheritance, `abstract`, `super` (exercise 2, steps 2.1–2.3)

**Q: What does `abstract class` mean?**
A class you can't create objects of directly: `new Human(...)` is a compile error. It exists only to be extended. `Human` holds what `Student` and `Worker` share (the names), so it's written once.

**Q: Can you declare a variable of an abstract type?**
Yes: `Human h = new Student("An", "Le", 8);`. The variable type is the parent, and the real object is the child. That's how one `List<Human>` can hold both students and workers.

**Q: What does `extends` mean?**
Inheritance, an "is-a" relationship: a `Student` **is a** `Human`. The child gets the parent's public methods (`getFirstName()`…) and adds its own (`grade`).

**Q: If `Human` is abstract, who calls its constructor?**
The subclass, with `super(firstName, lastName)`. When Java builds a Student, it first builds the "Human part".

**Q: Rules for `super(...)`?**
Exactly once per constructor, as the first line. A class can have many constructors, each with its own `super(...)`. If you don't write it, Java adds `super()`, which fails if the parent has no empty constructor (like `Human`). `super.method()` (with a dot) calls a parent method, with no limit.

**Q: How many constructors can an abstract class or a subclass have?**
As many as you want (overloading). `this(...)` calls another constructor of the same class; a constructor starts with either `this(...)` or `super(...)`, not both.

**Q: Can a subclass read a `private` field of its parent?**
No. `private` means only that class, even for subclasses. `Student` uses `getFirstName()`. (`protected` would allow subclasses.)

**Q: Why must the constructor call the setter and not assign the field?**
`this.grade = grade;` skips the check in `setGrade`, so `new Student("An", "Le", 99)` gets in. Calling the setter keeps one place for the rule.

**Q: `double` or `Double` for `weekSalary`?**
`double`: it's required, so it never needs to be `null`. Use the same type in the field, getter and setter. Mixing `Double` in the setter with a `double` field means `null` crashes on unboxing.

**Q: How do you choose a field's type?**
Text → `String`. A number with decimals → `double`, a whole number → `int`. Can it be unknown (`null`)? Then use the wrapper (`Integer`, `Double`). Real money software uses `BigDecimal`.

**Q: Why are `String` and `double` written differently?**
There are 8 primitives, all lowercase keywords (`int`, `double`, `boolean`, `char`…). `String` is a class, and classes start with a capital letter. There's no lowercase `string`.

**Q: `moneyPerHour()` for 500/week, 8 h/day, 5 days?**
`weekSalary / (workHoursPerDay * 5)` = 500 / 40 = 12.5. The brackets matter: `a / 5 * 8` is `(a / 5) * 8`. `500.0 / 0` gives `Infinity` (a double doesn't crash), so the setter refuses 0 hours (`<= 0`).

**Q: `||` vs `&&`, and short-circuit?**
`&&` is true only if both sides are; `||` is true if at least one is. Java stops early: in `x == null || x.isBlank()`, if `x` is `null`, `isBlank()` never runs. Always check `null` first.

---

## 15. `List`, sorting with `Comparator`, scope (exercise 2, steps 2.4–2.5)

**Q: How do you make a list and sort it by one field?**
```java
List<Student> students = new ArrayList<>();
students.add(new Student("Duc", "Dang", 1));
students.sort(Comparator.comparing(Student::getGrade));               // ascending
workers.sort(Comparator.comparing(Worker::moneyPerHour).reversed());  // descending
```
`Student::getGrade` means "for each element, call `getGrade()`". `comparing` sorts ascending; `.reversed()` flips it.

**Q: Why `List<Student> x = new ArrayList<>()` and not `ArrayList<Student> x`?**
`List` is the interface (what you can do), `ArrayList` is one implementation (how it's stored). Declaring the variable as `List` lets you switch the implementation later without changing other code.

**Q: `List.of(...)` vs `new ArrayList<>()`?**
`List.of(a, b)` is immutable: `add`, `remove` and `sort` throw `UnsupportedOperationException`. Wrap it to get a changeable list: `new ArrayList<>(List.of(a, b))`.

**Q: Two students have the same grade. Which comes first after sorting?**
The one added first. `List.sort` is *stable*: equal elements keep their original order (Mai before Huy, Minh before Bao). `.reversed()` reverses the comparison, not the list, so ties still keep insertion order (Long before Quang).

**Q: Sort by the right field.**
The task says "money per hour", so use `Worker::moneyPerHour`, not `getWeekSalary`. 600/week at 4 h/day = 30/h beats 900/week at 12 h/day = 15/h.

**Q: Why was `listWorker` "cannot find symbol"?**
Scope: a variable declared inside `{ ... }` exists only inside those braces. A missing `}` put `listWorker` inside the student for-loop, so the worker loop outside couldn't see it. Shift+Option+F in VS Code re-indents the file and makes a wrong brace obvious.

**Q: Why did `HRTest` not see `Student`?**
The file sits in `src/hr/` but had no `package hr;`. Classes in a package are found by package; the file's first line must declare it.

## 16. Merging into `List<Human>`, `thenComparing` (exercise 2, step 2.6)

**Q: How do you put Students and Workers in one list?**
Use the common parent type: `List<Human> all = new ArrayList<>(); all.addAll(students); all.addAll(workers);`. A `Student` is a `Human`, so it fits. `add` puts in one element, `addAll` a whole list.

**Q: How do you sort by 2 conditions?**
```java
all.sort(Comparator.comparing(Human::getFirstName).thenComparing(Human::getLastName));
```
`thenComparing` is used only when the first condition ties: `An Cao` before `An Nguyen`. Strings compare alphabetically (by character code, so uppercase letters sort before lowercase).

**Q: What does "void cannot be dereferenced" mean?**
You called a method on something that returns `void` (nothing). `list.sort(cmp).thenComparing(...)` closes `sort(` too early; `.thenComparing` must be on the comparator, inside the brackets.

**Q: Inside `for (Human h : all)`, can you call `h.getGrade()`?**
No: compile error. The variable type is `Human`, and `Human` has no `getGrade()`. The compiler checks the variable's type, not the real object's.

---

## Self-check questions

### Task 3: `enum`

**1. Why use an `enum` instead of a `String` for the battery type?**
**Answer:** A `String` accepts anything (`"lion"`, `"abc"`) and a typo only shows up at runtime, if ever. An enum allows only its listed values, so a typo like `BatteryType.LI_IONN` is a compile error.

**2. In another class, can you write just `LI_ION`?**
**Answer:** No. Write the enum name first: `BatteryType.LI_ION`.

### Task 4: `toString()`, `@Override`, `static`

**3. `price` is `null`: `"Price: " + price` doesn't crash, but `battery.model` with `battery == null` does. Why?**
**Answer:** Concatenation turns `null` into the text `"null"`. `battery.model` reads through a null reference (there's no object), so it throws `NullPointerException`.

**4. What happens if you write `public static String toString()`?**
**Answer:** Compile error: a static method can't override an instance method ("overriding method is static"), `@Override` isn't allowed on static methods, and inside it `model` has no object ("non-static variable cannot be referenced from a static context").

**5. Why is `StringBuilder` better than `+` when building a string in a loop?**
**Answer:** `String` is immutable, so every `+` creates a new String object. `StringBuilder` is one buffer you `append()` to, then call `toString()` once.

**6. What does `gsm.toString();` alone on a line print, and why?**
**Answer:** Nothing. It builds and returns the String, and the result is thrown away. You need `System.out.println(...)` to print it.

**7. Inside `toString()`, what does `this` refer to when you call `g2.toString()`?**
**Answer:** `g2`: `this` is the object in front of the dot.

**8. Can a static method be overridden? Why or why not?**
**Answer:** No. Overriding picks the version at runtime from the real object. A static method has no object; Java picks it at compile time from the class name.

### Task 5: Encapsulation

**9. If a field is `private`, can `main` in the same class still read it? Why?**
**Answer:** Yes. `private` means "only code inside this class", and `main` is written inside the class. It works per class, not per object.

**10. Why does `"   ".isEmpty()` return `false`?**
**Answer:** The string has 3 characters (spaces), and `isEmpty()` is true only for 0 characters. Use `isBlank()` to also treat whitespace-only as empty.

**11. The constructor already checks the values. Why do we still need `private`?**
**Answer:** The constructor runs only once, at creation. Without `private`, any class could later write `b.hoursIdle = -999.0` and skip every check. `private` + setters protect the object for its whole life.

### Task 6: Arrays and static fields

**12. An array has 3 elements. What happens with `phones[3] = p;`, and is it a compile error or a runtime error?**
**Answer:** Runtime error: `ArrayIndexOutOfBoundsException`. Valid indexes are 0, 1, 2. The compiler doesn't check index values.

**13. You put a print line inside the for-each loop by mistake. Your array has 3 phones. How many times does it run?**
**Answer:** 3 times: everything between the loop's `{` and `}` runs once per element. That's why `GSM.logGSM(GSM.iPhone4S)` printed the iPhone 4S three times.

**14. Why don't you write `new GSM(...)` in `GSMTest` to get the iPhone 4S?**
**Answer:** It already exists: the static field is created once when the class GSM is loaded. You just read it with `GSM.iPhone4S`.

### Task 7: The `Call` class

**15. Why is a phone number stored as `String` and not `int`?**
**Answer:** No math is done with it; an `int` loses the leading 0 and can't hold `+`, and large numbers overflow.

**16. Why is `duration` an `int` here, when earlier fields like `hoursIdle` were `Double`?**
**Answer:** Every call has a duration, so it never needs to be `null` ("unknown"). `hoursIdle` is optional, so it uses the wrapper type that can be `null`.

**17. After overriding `toString()`, what's the difference between `call.toString();` and `System.out.println(call);`?**
**Answer:** The first only returns the text and throws it away, so nothing appears. The second prints it: `println` calls `toString()` automatically.

### Tasks 8–10: Call history

**18. You have 2 calls: 120 s and 90 s. The price is 0.37 per minute. What is the total, and what would `210 / 60` give instead of `210 / 60.0`?**
**Answer:** 210 s = 3.5 min, so 3.5 × 0.37 = 1.295. `210 / 60` is integer division and gives `3`, so the total would be wrong (1.11).

**19. You call `gsm.deleteCallHistory(new Call("2026-12-22", "10:00", "0901", 120))` and a call with exactly these values is in the list. Is it removed? Why?**
**Answer:** No. `remove()` uses `equals()`, and the default `equals()` means "same object". The `new Call(...)` is a different object, even with the same values. Pass the same object you added, or override `equals()`.

**20. What happens if you forget `= new ArrayList<>()` on the `callHistory` field?**
**Answer:** The field is `null`, so the first `callHistory.add(call)` throws `NullPointerException`.

### Exercise 2, steps 2.1–2.3: Inheritance

**21. `Human` is abstract. Which of these compile: `new Human("An","Le")`, `Human h = new Student("An","Le",8)`, `List<Human> list = new ArrayList<>()`?**
**Answer:** Only the last two. You can't create a `Human` object, but you can use `Human` as a variable or list type that holds `Student`/`Worker` objects.

**22. `Human` has only the constructor `Human(String, String)`. What happens if the `Student` constructor doesn't call `super(...)`?**
**Answer:** Compile error. Java inserts `super()` automatically, but `Human` has no empty constructor.

**23. Your formula was `weekSalary * workHoursPerDay / 5 / workHoursPerDay`. Why did 8 h and 4 h give the same result?**
**Answer:** Multiplying and then dividing by `workHoursPerDay` cancels out, leaving `weekSalary / 5`, which is money per day. Per hour is `weekSalary / (workHoursPerDay * 5)`.

### Exercise 2, steps 2.4–2.5: Sorting lists

**24. What happens with `List<Student> s = List.of(st1, st2); s.sort(Comparator.comparing(Student::getGrade));`?**
**Answer:** Runtime error `UnsupportedOperationException`: `List.of` is immutable. Use `new ArrayList<>(List.of(st1, st2))`.

**25. Mai (5) was added before Huy (5). After sorting by grade, who is first? And after `.reversed()`?**
**Answer:** Mai both times. The sort is stable, and `.reversed()` flips the comparison, not the list, so equal elements keep insertion order.

**26. You declare `int total = 0;` inside a for-loop and print `total` after the loop. What happens?**
**Answer:** Compile error "cannot find symbol". `total` only exists inside the loop's `{ }`. Declare it before the loop.

### Exercise 2, step 2.6: Merging and sorting by 2 conditions

**27. Why must the merged list be `List<Human>` and not `List<Student>`?**
**Answer:** It has to hold both Students and Workers. `Human` is their common parent, so both fit; a `Worker` isn't a `Student`.

**28. `An Nguyen` and `An Cao`, sorted with `comparing(getFirstName)` only (no `thenComparing`). What order?**
**Answer:** Whichever was added first: the first names tie and the sort is stable. With `.thenComparing(getLastName)`, `An Cao` always comes first.

**29. What's wrong with `list.sort(Comparator.comparing(Human::getFirstName)).thenComparing(Human::getLastName);`?**
**Answer:** Compile error "void cannot be dereferenced": `sort` returns `void`, and `.thenComparing` is called on that. Move it inside: `list.sort(Comparator.comparing(...).thenComparing(...))`.

---

## Next practice steps (GSM exercise)

- [x] 1. `GSM`, `Battery`, `Display` in separate files, `GSM` holds `Battery` and `Display`
- [x] 2. Constructors: full + partial, model & manufacturer mandatory, unknown = `null`
- [x] 3. `enum BatteryType` as a new field of `Battery`
- [x] 4. Method to display all info + override `toString()` (`@Override` added, `logGSM` reuses `toString()`)
- [x] 5. Encapsulation: `private` fields, getters/setters with validation
- [x] 6. `GSMTest`: array of GSMs, print them, static `IPhone4S`
- [x] 7. `Call` class: date, time, dialed number, duration (seconds)
- [x] 8. `callHistory` as `ArrayList<Call>` in `GSM`
- [x] 9. Add / delete / clear calls
- [x] 10. Total price of calls, price per minute as a parameter
- [ ] 11. `GSMCallHistoryTest` (0.37/min, remove longest call, recalc, clear, print)
- [ ] Later: `Smartphone extends GSM` – practice inheritance and `@Override`

## Next practice steps (exercise 2: HR management)

- [x] 2.1 `abstract class Human`: firstName, lastName, constructor, getters/setters with checks
- [x] 2.2 `Student extends Human`: `grade`, `super(...)`, constructor uses `setGrade`
- [x] 2.3 `Worker extends Human`: `weekSalary`, `workHoursPerDay`, `moneyPerHour()`
- [x] 2.4 List of 10 students sorted by grade, ascending
- [x] 2.5 List of 10 workers sorted by money per hour, descending
- [x] 2.6 Merge both lists, sort by first name then last name

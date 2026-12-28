# Java OOP practice

Exercises for learning object-oriented programming in Java, with interview notes.

## Structure

| Folder | Content |
|---|---|
| `src/gsm/` | Exercise 1: GSM, Battery, Display, Call, call history, enum `BatteryType` |
| `src/hr/` | Exercise 2: abstract `Human`, `Student`, `Worker`, sorting lists with `Comparator` |
| `src/animal/` | Exercise 3: abstract `Animal implements ISound`, Dog, Frog, Cat, Kitten, Tomcat, average age per kind |
| `src/restassured/` | RestAssured API-testing practice (separate topic) |
| `notes/` | Interview Q&A: OOP pillars, interfaces, static, equals/hashCode, collections, exceptions, Stream API |

## Run

Open the folder in VS Code with the Java extension, or from the terminal:

```bash
javac -d bin src/hr/*.java && java -cp bin hr.HRTest
```

`src/gsm/GSMTest.java` and `src/restassured/` need jars in `lib/` (TestNG, Hamcrest, RestAssured). `lib/` is not committed; download the jars from Maven Central and put them there.

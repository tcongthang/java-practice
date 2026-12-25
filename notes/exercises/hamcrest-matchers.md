# Hamcrest matchers cheat sheet (RestAssured `then().body(...)`)

Import: `import static org.hamcrest.Matchers.*;`
Use: `.body("json.path", matcher)` · read as English: "firstname is equal to Jim".

## 1. Equality / null
| Matcher | Meaning | Restful Booker example |
|---|---|---|
| `equalTo(x)` | equals x | `.body("firstname", equalTo("Jim"))` |
| `is(x)` | same as equalTo (reads nicer) | `.body("depositpaid", is(true))` |
| `not(m)` | opposite of matcher m | `.body("firstname", not(equalTo("")))` |
| `nullValue()` | is null | `.body("missing", nullValue())` |
| `notNullValue()` | is not null | `.body("bookingid", notNullValue())` |
| `anything()` | always passes | rarely used |

## 2. Numbers
| Matcher | Meaning | Example |
|---|---|---|
| `greaterThan(n)` | > n | `.body("bookingid", greaterThan(0))` |
| `greaterThanOrEqualTo(n)` | >= n | `.body("totalprice", greaterThanOrEqualTo(0))` |
| `lessThan(n)` | < n | `.time(lessThan(3000L))` |
| `lessThanOrEqualTo(n)` | <= n | |
| `closeTo(x, delta)` | double near x | `closeTo(29.99, 0.01)` |

## 3. Strings
| Matcher | Meaning | Example |
|---|---|---|
| `containsString("a")` | contains | `.body("additionalneeds", containsString("Break"))` |
| `startsWith("a")` / `endsWith("a")` | starts / ends with | `.body("bookingdates.checkin", startsWith("2026"))` |
| `equalToIgnoringCase("a")` | equal, ignore case | |
| `emptyString()` / `emptyOrNullString()` | "" / "" or null | `not(emptyString())` |
| `matchesPattern("regex")` | regex | `matchesPattern("\\d{4}-\\d{2}-\\d{2}")` for a date |

## 4. Lists (JSON array)
| Matcher | Meaning | Example (`GET /booking`) |
|---|---|---|
| `hasSize(n)` / `hasSize(m)` | list size | `.body("bookingid", hasSize(greaterThan(0)))` |
| `empty()` / `not(empty())` | empty list or not | `.body("bookingid", not(empty()))` |
| `hasItem(x)` | contains one item x | `.body("bookingid", hasItem(myId))` (search test API-07) |
| `hasItems(x, y)` | contains all of these | |
| `everyItem(m)` | every item matches m | `.body("bookingid", everyItem(greaterThan(0)))` |
| `contains(x, y)` | exactly these, **in order** | |
| `containsInAnyOrder(x, y)` | exactly these, any order | |

## 5. Objects (JSON object / Map)
| Matcher | Meaning | Example |
|---|---|---|
| `hasKey("k")` | object has key k | `.body("booking", hasKey("firstname"))` |
| `hasValue(v)` | object has value v | |
| `hasEntry("k", v)` | has key k = v | `.body("booking", hasEntry("lastname", "Brown"))` |

## 6. Type
| Matcher | Meaning | Example |
|---|---|---|
| `instanceOf(C.class)` | value is of type C | `.body("bookingid", instanceOf(Integer.class))` |

## 7. Combine
| Matcher | Meaning | Example |
|---|---|---|
| `allOf(m1, m2)` | all must match (AND) | `allOf(greaterThan(0), lessThan(100000))` |
| `anyOf(m1, m2)` | at least one (OR) | `anyOf(equalTo(200), equalTo(201))` |

## Traps
- `hasSize` only works on a **list**. `bookingid` in the POST response is a number, so use `greaterThan(0)`.
- JSON numbers arrive as `Integer` (or `Float` for decimals). `equalTo(111L)` fails against `111`, so match the type.
- Never `equalTo(<server generated id>)`; ids change every run.
- Other places use matchers too: `.statusCode(anyOf(...))`, `.header("Content-Type", containsString("json"))`, `.time(lessThan(...))`.

## Interview Q&A
- **What is a matcher?** An object that checks a value against a condition and explains the mismatch (Hamcrest library).
- **Matcher vs assertEquals?** A matcher checks inside `then()` without extracting; `assertEquals` checks values already pulled into variables. Matchers can be combined (`allOf`, `everyItem`).
- **`contains` vs `hasItems`?** `contains` = exactly these items in this order; `hasItems` = these are somewhere in the list, others allowed.

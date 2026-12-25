# RestAssured cheat sheet (given / when / then)

Don't memorize. Remember the 3 questions, let VS Code list the methods (`given().` then Ctrl+Space).

Imports:
```java
import static io.restassured.RestAssured.*;   // given, when, get, post...
import static org.hamcrest.Matchers.*;        // equalTo, notNullValue...
import io.restassured.http.ContentType;
import io.restassured.response.Response;
```

## given(): "What do I send with the request?"
| Method | Sends | Example (Restful Booker) |
|---|---|---|
| `contentType(ContentType.JSON)` | header `Content-Type: application/json` | POST /booking, POST /auth |
| `body(String / Map / POJO)` | request body | `.body(jsonText)` |
| `header("name", "value")` | any header | `.header("Accept", "application/json")` |
| `cookie("name", "value")` | cookie | `.cookie("token", token)` (PUT/PATCH/DELETE) |
| `auth().preemptive().basic(u, p)` | Basic auth | `.basic("admin", "password123")` |
| `auth().oauth2(token)` | `Authorization: Bearer ...` | other APIs |
| `queryParam("k", v)` | `?k=v` | `.queryParam("firstname", "Jim")` (API-07) |
| `pathParam("id", v)` | fills `{id}` | or pass it directly: `get("/booking/{id}", id)` |
| `log().all()` | prints the request | debugging |

## when(): "Where, with which HTTP method?" (the request is SENT here)
| Method | Use | Restful Booker |
|---|---|---|
| `get(path)` | read | `/booking`, `/booking/{id}` |
| `post(path)` | create | `/booking`, `/auth` |
| `put(path)` | replace all fields | `/booking/{id}` + token |
| `patch(path)` | change some fields | `/booking/{id}` + token |
| `delete(path)` | delete | `/booking/{id}` + token, returns 201 (bug) |

## then(): "What do I check?"
| Method | Checks | Example |
|---|---|---|
| `statusCode(n)` | status | `.statusCode(200)` |
| `body(path, matcher)` | a JSON field | `.body("token", notNullValue())` |
| `body(matcher)` | the whole body | `.body(containsString("Not Found"))` |
| `contentType(ContentType.JSON)` | response Content-Type | API-17 |
| `header("name", matcher)` | a response header | `.header("Server", notNullValue())` |
| `time(lessThan(3000L))` | response time (ms) | API-14 |
| `log().ifValidationFails()` | prints response only on failure | debugging |
| `extract().path("x")` | takes a value out (not a check) | `int id = ...extract().path("bookingid");` |
| `extract().response()` | takes the whole Response out | long style + TestNG asserts |

More: `hamcrest-matchers.md` (all matchers) · `framework/src/test/java/api/ThenBodyExamplesTest.java` (every `then().body` form).

## Template to copy
```java
given()
    .contentType(ContentType.JSON)    // what I send
    .body(body)
.when()
    .post("/path")                    // where + method
.then()
    .statusCode(200)                  // what I check
    .body("field", equalTo(value));
```

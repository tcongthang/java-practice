package api;

import base.BaseApi;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

/*
 * ===== EXAMPLES: every way to use then().body(...) =====
 * Learning reference, not a real test case. Read it, run it, break it on purpose.
 * Run: mvn clean test -Dtest=ThenBodyExamplesTest
 *
 * GET /booking/{id} returns (no "booking." wrapper, no bookingid):
 * {"firstname":"Ann","lastname":"Lee","totalprice":250,"depositpaid":false,
 *  "bookingdates":{"checkin":"2026-02-01","checkout":"2026-02-03"},"additionalneeds":"Lunch"}
 *
 * Which one to use?
 *   one field, one check              -> A  body(path, matcher)            (90% of the time)
 *   many fields, short code           -> B  body(path, m, path, m, ...)
 *   check the whole body as text      -> C  body(matcher)
 *   check the shape of an object      -> D  body(path, hasKey / hasEntry)
 *   many fields under the same parent -> E  rootPath(...) then short paths
 *   path built from a variable        -> F  body("a.%s", withArgs(x), matcher)
 *   value needed later (not a check)  -> G  extract().path(...)
 */
public class ThenBodyExamplesTest extends BaseApi {

    @Test
    public void thenBodyExamples() {
        // setup: create a booking (POST with a raw JSON String = given().body(String))
        String body = """
                {
                  "firstname": "Ann", "lastname": "Lee", "totalprice": 250, "depositpaid": false,
                  "bookingdates": { "checkin": "2026-02-01", "checkout": "2026-02-03" },
                  "additionalneeds": "Lunch"
                }
                """;
        int id = given().contentType(ContentType.JSON).body(body)
                .when().post("/booking")
                .then().statusCode(200)
                .body("booking.firstname", equalTo("Ann"))          // POST response: "booking." prefix
                .extract().path("bookingid");                       // G: take a value out

        given()
        .when()
            .get("/booking/{id}", id)                               // {id} = path param
        .then()
            .statusCode(200)

            // A. body(String path, Matcher): one field, one condition
            .body("firstname", equalTo("Ann"))                    // String
            .body("totalprice", equalTo(250))                     // number -> Integer
            .body("depositpaid", is(false))                       // boolean
            .body("bookingdates.checkin", equalTo("2026-02-01"))  // nested field: dot path
            .body("additionalneeds", containsString("Lun"))       // other matcher, same shape

            // B. body(path, matcher, path, matcher, ...): several pairs in one call
            .body("firstname", equalTo("Ann"),
                  "lastname", equalTo("Lee"))

            // C. body(Matcher): the WHOLE body as one String (no path) - weak check
            .body(containsString("\"lastname\":\"Lee\""))

            // D. body(path, map matcher): check the shape of an object
            .body("bookingdates", hasKey("checkout"))                 // key exists
            .body("bookingdates", hasEntry("checkout", "2026-02-03")) // key = value
            .body("$", not(hasKey("bookingid")))                      // "$" = root; GET has no bookingid

            // E. rootPath(...): set a common parent once, then use short paths
            .rootPath("bookingdates")
                .body("checkin", equalTo("2026-02-01"))
                .body("checkout", equalTo("2026-02-03"))
            .detachRootPath("bookingdates")                           // back to the root

            // F. body(path with %s, withArgs(...), matcher): path built from a variable
            .body("bookingdates.%s", withArgs("checkout"), equalTo("2026-02-03"));
    }
}

package api;

import base.BaseApi;
import framework.config.ConfigReader;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

/*
 * Lesson 2.7: PUT /booking/{id} (replace ALL fields of a booking)
 *   API-08 update WITH token    -> 200, response = new data, GET shows new data
 *   API-09 update WITHOUT token -> 403, GET shows the OLD data (nothing changed)
 *
 * PUT needs: id in the path + Cookie token + Content-Type/Accept JSON + body with ALL 6 fields.
 * Missing a field -> 400 (verified with curl).
 *
 * Every test is independent: it gets its own token and creates its own booking.
 * The two private helpers below remove copy-paste inside this class.
 * NOTICE THE PAIN: BookingTest and AuthTest have the same code again.
 * Day 3 moves it into AuthClient / BookingClient and replaces the text block with a POJO.
 */
public class UpdateBookingTest extends BaseApi {

    // Old data (what we create) and new data (what PUT sends)
    private static final String OLD_FIRSTNAME = "Jim";
    private static final String NEW_FIRSTNAME = "James";
    private static final String LASTNAME = "Brown";
    private static final String CHECKIN = "2026-01-01";
    private static final String CHECKOUT = "2026-01-05";

    @Test
    public void updateWithTokenChangesBooking() {
        String token = getToken();
        int id = createBooking(OLD_FIRSTNAME, 111, true, "Breakfast");

        String newBody = bookingJson(NEW_FIRSTNAME, 222, false, "Dinner");

        // PUT: the only step that needs the token
        given()
            .contentType(ContentType.JSON)
            .accept("application/json")   // NOT ContentType.JSON: that sends 4 types and this API answers 418
            .cookie("token", token)
            .body(newBody)
        .when()
            .put("/booking/{id}", id)
        .then()
            .statusCode(200)
            .body("firstname", equalTo(NEW_FIRSTNAME))      // PUT response: no "booking." wrapper
            .body("totalprice", equalTo(222))
            .body("depositpaid", equalTo(false))
            .body("additionalneeds", equalTo("Dinner"));

        // GET: prove the change was SAVED, not only echoed back
        given()
        .when()
            .get("/booking/{id}", id)
        .then()
            .statusCode(200)
            .body("firstname", equalTo(NEW_FIRSTNAME))
            .body("lastname", equalTo(LASTNAME))             // unchanged field still there
            .body("totalprice", equalTo(222))
            .body("depositpaid", equalTo(false))
            .body("bookingdates.checkin", equalTo(CHECKIN))
            .body("bookingdates.checkout", equalTo(CHECKOUT))
            .body("additionalneeds", equalTo("Dinner"));
    }

    @Test
    public void updateWithoutTokenIsForbidden() {
        int id = createBooking(OLD_FIRSTNAME, 111, true, "Breakfast");

        // PUT without cookie -> refused
        given()
            .contentType(ContentType.JSON)
            .accept("application/json")
            .body(bookingJson(NEW_FIRSTNAME, 222, false, "Dinner"))
        .when()
            .put("/booking/{id}", id)
        .then()
            .statusCode(403)
            .body(containsString("Forbidden"));

        // GET: a 403 alone is not enough, the data must be UNCHANGED
        given()
        .when()
            .get("/booking/{id}", id)
        .then()
            .statusCode(200)
            .body("firstname", equalTo(OLD_FIRSTNAME))
            .body("totalprice", equalTo(111));
    }

    // ---------- helpers (Day 3: move to AuthClient / BookingClient) ----------

    /** POST /auth with the config account, returns the token. */
    private String getToken() {
        String body = """
                {"username": "%s", "password": "%s"}
                """.formatted(ConfigReader.getString("username"), ConfigReader.getString("password"));
        return given()
                .contentType(ContentType.JSON)
                .body(body)
            .when()
                .post("/auth")
            .then()
                .statusCode(200)
                .body("token", not(emptyOrNullString()))
                .extract().path("token");
    }

    /** POST /booking, returns the new id. */
    private int createBooking(String firstname, int totalprice, boolean depositpaid, String additionalneeds) {
        return given()
                .contentType(ContentType.JSON)
                .body(bookingJson(firstname, totalprice, depositpaid, additionalneeds))
            .when()
                .post("/booking")
            .then()
                .statusCode(200)
                .extract().path("bookingid");
    }

    /** Full booking JSON (PUT needs ALL fields, so POST and PUT share this). */
    private String bookingJson(String firstname, int totalprice, boolean depositpaid, String additionalneeds) {
        return """
                {
                  "firstname": "%s",
                  "lastname": "%s",
                  "totalprice": %d,
                  "depositpaid": %b,
                  "bookingdates": { "checkin": "%s", "checkout": "%s" },
                  "additionalneeds": "%s"
                }
                """.formatted(firstname, LASTNAME, totalprice, depositpaid, CHECKIN, CHECKOUT, additionalneeds);
    }
}

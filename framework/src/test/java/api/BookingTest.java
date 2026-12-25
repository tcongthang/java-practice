package api;

import base.BaseApi;
import io.restassured.http.ContentType;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;

import org.testng.annotations.Test;
/*
 * API-04 (version 1, NO POJO): create a booking with a raw JSON String.
 * Goal of this version: make it work, then NOTICE the pain. Version 2 will fix the pain with a POJO.
 *
 * THE API (verified live)
 *   POST /booking
 *   header  Content-Type: application/json
 *   body    {"firstname":"Jim","lastname":"Brown","totalprice":111,"depositpaid":true,
 *            "bookingdates":{"checkin":"2026-01-01","checkout":"2026-01-05"},"additionalneeds":"Breakfast"}
 *   returns 200 and
 *           {"bookingid":5041,"booking":{ ...the same data you sent... }}
 *
 * STEPS
 *  1. Class extends your API base class (so baseURI is already set).
 *  2. One @Test. In given(): tell the server the body is JSON, then pass the body as a String.
 *       Hint: a Java String with quotes inside needs \"  ... or look up "text blocks" (""" ... """, Java 15+).
 *  3. when(): which HTTP method? which path?
 *  4. then(): check the status code (which one? read THE API above, not a guess).
 *  5. Still in then(): check that the response has the same firstname you sent.
 *       Hint: body("path.to.field", matcher). The field is INSIDE "booking", so the path has a dot.
 *       Hint: the matcher for "is equal to" comes from org.hamcrest.Matchers.
 *  6. Check bookingid exists.  Hint: there's a matcher for "not null".
 *  7. Run it, then open the Allure report: find your request body and the response.
 *
 * AFTER IT'S GREEN, answer these (they are the reason for the POJO in version 2):
 *   a) To also check lastname, totalprice, depositpaid, both dates, additionalneeds: how many lines would you add?
 *   b) Put a typo in a JSON key in your String (e.g. "firstnam"). Does the compiler warn you? What does the API do?
 *   c) API-05..11 need the same booking again. Would you copy-paste the String?
 *   d) What if you could write  assertEquals(responseBooking, sentBooking)  in ONE line? What would Java need to know?
 *
 * FIX-IF
 *   status 500                      -> a field is missing or a JSON value has the wrong type (the API's own bug, see API-12)
 *   status 500 too                  -> Content-Type header missing or a key typo (Restful Booker answers 500 for all of these, verified)
 *   "Connection refused localhost"  -> the class doesn't extend the API base class
 *   path not found / null           -> the response path needs the "booking." prefix
 */
public class BookingTest extends BaseApi{
    private Integer bookingId = null;
    @Test
    public void createdBookingCanBeReadBack(){
        // 1. Test data: one variable per field, reused for the request AND the asserts
        String firstname = "Jim";
        String lastname = "Brown";
        int totalprice = 111;
        boolean depositpaid = true;
        String checkin = "2026-01-01";
        String checkout = "2026-01-05";
        String additionalneeds = "Breakfast";

        // 2. Body: text block + placeholders (%s String in quotes, %d int and %b boolean without quotes)
        String body = """
                {
                  "firstname": "%s",
                  "lastname": "%s",
                  "totalprice": %d,
                  "depositpaid": %b,
                  "bookingdates": {
                    "checkin": "%s",
                    "checkout": "%s"
                  },
                  "additionalneeds": "%s"
                }
                """.formatted(firstname, lastname, totalprice, depositpaid, checkin, checkout, additionalneeds);

        // 3. POST: create, check, take the id out (POST response wraps the data in "booking.")
        this.bookingId = given()
            .contentType(ContentType.JSON)
            .body(body)
        .when()
            .post("/booking")
        .then()
            .statusCode(200)
            .body("bookingid", greaterThan(0))
            .body("booking.firstname", equalTo(firstname))
            .body("booking.lastname", equalTo(lastname))
            .extract().path("bookingid");
        System.out.println("Created bookingid = " + bookingId);

        // 4. GET by id: all 6 fields must equal what was sent (GET response has no "booking." wrapper)
        given()
        .when()
            .get("/booking/{id}", bookingId)
        .then()
            .statusCode(200)
            .body("firstname", equalTo(firstname))
            .body("lastname", equalTo(lastname))
            .body("totalprice", equalTo(totalprice))
            .body("depositpaid", equalTo(depositpaid))
            .body("bookingdates.checkin", equalTo(checkin))
            .body("bookingdates.checkout", equalTo(checkout))
            .body("additionalneeds", equalTo(additionalneeds));
    }
    @Test(dependsOnMethods = "createdBookingCanBeReadBack")
    public void deleteBookingId(){
        given().auth().preemptive().basic("admin", "password123")
        .when()
            .delete("/booking/{id}", bookingId)
        .then()
            .statusCode(201);
    }
    @Test(dependsOnMethods = "deleteBookingId")
    public void deletedBookingReturns404(){
        given()
        .when()
            .get("/booking/{id}", bookingId)
        .then()
            .statusCode(404)
            .body(containsString("Not Found"));
    }
}

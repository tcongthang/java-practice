package api;

import base.BaseApi;
import io.restassured.http.ContentType;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.theInstance;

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
public class CreateBookingTest extends BaseApi{

    @Test
    public void createdBookingCanBeReadBack(){
        // Text block (Java 15+): paste JSON as-is, no \" escaping needed
        String firstname = "Jim";
        String lastname = "Brown";
        Integer totalprice = 111;
        Boolean depositpaid = true;
        String additionalneeds = "Breakfast";
        String body = """
                {
                  "firstname": "%s",
                  "lastname": "%s",
                  "totalprice": %d,
                  "depositpaid": %b,
                  "bookingdates": {
                    "checkin": "2026-01-01",
                    "checkout": "2026-01-05"
                  },
                  "additionalneeds": "%s"
                }
                """.formatted(firstname,lastname,totalprice,depositpaid,additionalneeds);
        int bookingid = given()
            .contentType(ContentType.JSON)
            .body(body)
        .when().post("/booking")
        .then()
            .statusCode(200)
            .body("bookingid",greaterThan(0) )
            .body("booking.lastname",equalTo(lastname))
            .body("booking.firstname", equalTo(firstname))
            .extract().path("bookingid");
        System.out.println("Created bookingid = " + bookingid);
        given()
        .contentType(ContentType.JSON)
        .when().get("booking/{id}",bookingid)
        .then()
            .statusCode(200)
            .body("firstname", equalTo(firstname),
                    "lastname",equalTo(lastname));

            // // A. body(String path, Matcher): one field, one condition
            // .body("firstname", equalTo("Ann"))                    // String
            // .body("totalprice", equalTo(250))                     // number -> Integer
            // .body("depositpaid", is(false))                       // boolean
            // .body("bookingdates.checkin", equalTo("2026-02-01"))  // nested field: dot path
            // .body("additionalneeds", containsString("Lun"))       // other matcher, same shape


    }

}

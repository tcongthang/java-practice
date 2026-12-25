package api;

import base.BaseApi;
import framework.models.Booking;
import framework.models.BookingDates;
import io.restassured.http.ContentType;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

import org.testng.annotations.Test;

/*
 * API-04 (version 2, POJO): same create-booking test as BookingTest, but the body is a Java object.
 * RestAssured gives the object to Jackson, Jackson reads the getters and writes the JSON.
 */
public class BookingPojoTest extends BaseApi {

    @Test
    public void createBookingFromPojo() {
        // 1. data
        BookingDates dates = new BookingDates("2026-01-01", "2026-01-05");

        Booking booking = new Booking();
        booking.setFirstname("Jim");
        booking.setLastname("Brown");
        booking.setTotalprice(111);          // int 111 -> Integer (autoboxing)
        booking.setDepositpaid(true);        // boolean true -> Boolean (autoboxing)
        booking.setBookingdates(dates);      // the variable from line 22, not the class name
        booking.setAdditionalneeds("Breakfast");

        // 2. send + 3. check
        // TODO: given() ... .body(booking) ... post("/booking") ... then() statusCode 200
        //       + body("booking.firstname", equalTo(booking.getFirstname()))
        given()
            .contentType(ContentType.JSON)
            .body(booking)
        .when()
            .post("/booking")
        .then()
            .statusCode(200)
            .body("booking.firstname", equalTo(booking.getFirstname()));
    }
}

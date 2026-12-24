package framework.unit;

import org.testng.annotations.Test;

import framework.base.BaseApi;

import static io.restassured.RestAssured.*;     // given(), when(), get() ...
import static org.testng.Assert.*;

/**
 * API-01: health check.  GET /ping  ->  201 (verified live; yes 201, not 200)
 *
 * LEARN:
 *  - REST basics: method (GET), path (/ping), status code (201 = Created).
 *  - RestAssured style:  given()  -> request setup (headers, body, params)
 *                        when()   -> the call    (get / post / put / delete)
 *                        then()   -> the checks  (statusCode, body ...)
 *  - "import static" lets you write given() instead of RestAssured.given().
 */
public class HealthCheckTest extends BaseApi {

    // TODO 1 - add @Test above the method, then write ONE chain:
    //          given() . when() . get("____") . then() . statusCode(____)
    @Test
    public void testConnectionURI (){
        given()
        .when().get("/ping")
        .then()
            .statusCode(201);
    }
    // TODO 2 (option B, same test another way) - keep the Response and assert with TestNG:
    //          Response response = get("/ping");                     // import io.restassured.response.Response
    //          assertEquals(response.getStatusCode(), ____);
    //          THINK: which style gives a clearer failure message?
    //
    // FIX-IF:
    //  - "cannot find symbol given()"              -> the import static line above is missing
    //  - "Expected status code <201> but was <..>" -> read the real code; never "fix" by changing 201 without checking the API
    //  - test hangs / UnknownHostException         -> no internet or the site is down: open the URL in a browser
    public void pingReturns201() {
        // TODO
    }
}

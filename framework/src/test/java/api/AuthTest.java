package api;

import static org.hamcrest.Matchers.*;

import org.testng.annotations.Test;
import static io.restassured.RestAssured.*;
import io.restassured.http.ContentType;

import base.BaseApi;
import framework.config.ConfigReader;

public class AuthTest extends BaseApi{
    @Test
    public void validLoginReturnsToken(){
        String body = """
        {
        "username":"%s",
        "password":"%s"
        }
        """.formatted(ConfigReader.getString("username"), ConfigReader.getString("password"));
        String token = given()
            .contentType(ContentType.JSON)
            .body(body)
        .when()
            .post("/auth")
        .then()
            .statusCode(200)
            .body("token",notNullValue())
            .body("token",not(emptyOrNullString()))
            .time(lessThan(3000L))
            .extract().path("token");
    }
    @Test
    public void wrongPasswordIsRejected(){
        String body = """
        {
        "username":"%s",
        "password":"invalid"
        }
        """.formatted(ConfigReader.getString("username"), ConfigReader.getString("password"));
        String token = given().log().all()
            .contentType(ContentType.JSON)
            .body(body)
        .when()
            .post("/auth")
        .then().log().all()
            .statusCode(200)
            .body("token",nullValue())
            .body("reason", equalTo("Bad credentials"))
            .time(lessThan(3000L))
            .extract().path("token");
    }
}

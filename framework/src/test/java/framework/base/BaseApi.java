package framework.base;

import framework.config.ConfigReader;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;

import static io.restassured.RestAssured.baseURI;

import org.testng.annotations.BeforeClass;

/**
 * Parent of every API test class.
 * Chain: BaseTest (loads config once per suite) <- BaseApiTest (RestAssured setup) <- HealthCheckTest ...
 *
 * LEARN:
 *  - OOP inheritance: this class gets BaseTest's @BeforeSuite for free.
 *  - abstract: nobody runs BaseApiTest by itself; it only gives setup to API tests.
 *  - static field: RestAssured.baseURI is ONE shared value for every request in the run.
 */
public abstract class BaseApi extends BaseTest {

    @BeforeClass
    public void setUpRestAssured() {
        // TODO - set the RestAssured base URL from config
        //        1) read the value:   ConfigReader.getString("____")      (key name? look in config.properties)
        //        2) assign it to:     RestAssured.______                   (static field, see LEARN above)
        String apiBaseUrl = ConfigReader.getString("apiBaseUrl");
        
        RestAssured.baseURI = apiBaseUrl;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        // Allure: attach every HTTP request + response to the report.
        // replaceFiltersWith (not filters) so the filter is not added again for each API test class.
        RestAssured.replaceFiltersWith(new AllureRestAssured());

        // THINK: why @BeforeClass and not @BeforeSuite here?
        //        (which @BeforeSuite runs first? is config already loaded when this runs?)
        //
        // FIX-IF:
        //  - "Connection refused ... localhost:8080"  -> baseURI was never set (RestAssured default is localhost)
        //  - "Missing config key: ..."                -> key name typo, or the test class doesn't extend BaseApiTest
    }

    // LATER (Day 2-3): common request setup goes here, e.g. JSON content type, logging on failure,
    //                  and a helper to get an auth token (API-02, API-08).
}

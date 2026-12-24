package framework.unit;
import org.testng.annotations.*;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.*;
import framework.config.ConfigReader;
import framework.base.BaseTest;
public class SmokeTest extends BaseTest {
    
    
    @Test
    public void frameworkIsReady(){
        
        assertTrue(true);
    }
    @Test
    public void configIsLoaded(){
        String apiBaseUrl = ConfigReader.getString("apiBaseUrl");
        assertEquals(apiBaseUrl, "https://restful-booker.herokuapp.com");
    }
}


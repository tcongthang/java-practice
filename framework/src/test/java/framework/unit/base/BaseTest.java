package framework.unit.base;
import org.testng.annotations.*;
import framework.config.ConfigReader;
import framework.exception.ConfigException;

public abstract class BaseTest {
    private String configFile = "src/main/resources/config.properties";
    @BeforeSuite
    public void setup() throws ConfigException{
        ConfigReader.load(configFile);

    }
}

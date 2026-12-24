package framework.unit;

import framework.config.ConfigReader;
import framework.exception.ConfigException;
import org.testng.annotations.*;
import static org.testng.Assert.*;

public class ConfigReaderTest {

    @BeforeClass
    public void loadConfig() throws ConfigException {          // load() ném checked exception gì?
        ConfigReader.load("src/main/resources/config.properties");
    }

    @Test
    public void readsValuesFromFile() {
        assertEquals(ConfigReader.getString("browser"), "chrome");
        assertEquals(ConfigReader.getInt("timeoutSeconds"), 10);
        assertFalse(ConfigReader.getBollean("headless"));
    }

    @Test
    public void missingFileThrowsConfigException() {
        assertThrows(ConfigException.class, () -> ConfigReader.load("khong-co.properties"));
    }

    @Test
    public void missingKeyThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> ConfigReader.getString("browsr"));
    }
}
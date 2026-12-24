package framework.config;

import framework.exception.ConfigException;
import java.io.*;
import java.util.Properties;

public final class ConfigReader {
    private static final Properties props = new Properties();

    private ConfigReader() { }                  // vì sao private?

    public static void load(String fileName) throws ConfigException {

        try (InputStream in = new BufferedInputStream(new FileInputStream(fileName))) {
            props.load(in);
        } catch (IOException e) {
            throw new ConfigException("Cannot read config: " + fileName, e);
        }
    }

    public static String getString(String key) {
        String fromCommandLine = System.getProperty(key);
        if (fromCommandLine != null) return fromCommandLine;
        
        String value = props.getProperty(key);
        if (value == null) throw new IllegalArgumentException("Missing config key: " + key);
        return value;
    }

    public static int getInt(String key) {
        return Integer.parseInt(getString(key));   // String → int
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(getString(key)); 
    }
}
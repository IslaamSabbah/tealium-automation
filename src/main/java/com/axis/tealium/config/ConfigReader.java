package com.axis.tealium.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

// Singleton config reader — loads config.properties once and reuses it across the run
public class ConfigReader {

    private static final Logger log = LoggerFactory.getLogger(ConfigReader.class);
    private static final String CONFIG_FILE = "src/test/resources/config.properties";

    private static ConfigReader instance;
    private final Properties properties;

    private ConfigReader() {
        properties = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            properties.load(fis);
            log.info("Config loaded from: {}", CONFIG_FILE);
        } catch (IOException e) {
            throw new RuntimeException("Cannot load config file: " + CONFIG_FILE, e);
        }
    }

    public static ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
        }
        return instance;
    }

    public String getBaseUrl()         { return getProperty("base.url"); }
    public String getBrowser()         { return getProperty("browser"); }
    public boolean isHeadless()        { return Boolean.parseBoolean(getProperty("headless")); }
    public int getImplicitWait()       { return Integer.parseInt(getProperty("implicit.wait")); }
    public int getExplicitWait()       { return Integer.parseInt(getProperty("explicit.wait")); }
    public int getPageLoadTimeout()    { return Integer.parseInt(getProperty("page.load.timeout")); }
    public String getTestDataFile()    { return getProperty("test.data.file"); }

    private String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new RuntimeException("Missing config property: " + key);
        }
        return value.trim();
    }
}

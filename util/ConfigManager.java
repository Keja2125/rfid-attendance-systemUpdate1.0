package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Singleton configuration manager for loading and accessing application configuration.
 * Reads from resources/config.properties file.
 */
public class ConfigManager {
    
    private static ConfigManager instance;
    private Properties properties;
    
    private static final String CONFIG_FILE = "resources/config.properties";
    
    /**
     * Private constructor for singleton pattern.
     */
    private ConfigManager() {
        properties = new Properties();
        loadProperties();
    }
    
    /**
     * Gets the singleton instance of ConfigManager.
     * @return The ConfigManager instance
     */
    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }
    
    /**
     * Loads properties from the configuration file.
     */
    private void loadProperties() {
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            properties.load(fis);
            System.out.println("✓ Configuration loaded successfully from " + CONFIG_FILE);
        } catch (IOException e) {
            System.err.println("✗ Error loading configuration file: " + e.getMessage());
            System.err.println("Using default values...");
            setDefaultProperties();
        }
    }
    
    /**
     * Sets default properties if configuration file cannot be loaded.
     */
    private void setDefaultProperties() {
        properties.setProperty("database.url", "jdbc:mysql://localhost:3306/rfid_attendance");
        properties.setProperty("database.user", "root");
        properties.setProperty("database.password", "");
        properties.setProperty("email.from", "");
        properties.setProperty("email.password", "");
        properties.setProperty("email.smtp.host", "smtp.gmail.com");
        properties.setProperty("email.smtp.port", "587");
    }
    
    /**
     * Gets a property value by key.
     * @param key The property key
     * @return The property value, or null if not found
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }
    
    /**
     * Gets a property value with a default fallback.
     * @param key The property key
     * @param defaultValue The default value if key not found
     * @return The property value or default value
     */
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
    
    // Convenience methods for common properties
    
    /**
     * Gets the database URL.
     * @return Database URL
     */
    public String getDatabaseUrl() {
        return getProperty("database.url", "jdbc:mysql://localhost:3306/rfid_attendance");
    }
    
    /**
     * Gets the database username.
     * @return Database username
     */
    public String getDatabaseUser() {
        return getProperty("database.user", "root");
    }
    
    /**
     * Gets the database password.
     * @return Database password
     */
    public String getDatabasePassword() {
        return getProperty("database.password", "");
    }
    
    /**
     * Gets the email sender address.
     * @return Email from address
     */
    public String getEmailFrom() {
        return getProperty("email.from", "");
    }
    
    /**
     * Gets the email password/app password.
     * @return Email password
     */
    public String getEmailPassword() {
        return getProperty("email.password", "");
    }
    
    /**
     * Gets the SMTP host.
     * @return SMTP host
     */
    public String getSmtpHost() {
        return getProperty("email.smtp.host", "smtp.gmail.com");
    }
    
    /**
     * Gets the SMTP port.
     * @return SMTP port
     */
    public String getSmtpPort() {
        return getProperty("email.smtp.port", "587");
    }
    
    /**
     * Checks if email configuration is complete.
     * @return true if email is configured, false otherwise
     */
    public boolean isEmailConfigured() {
        String from = getEmailFrom();
        String password = getEmailPassword();
        return from != null && !from.isEmpty() && 
               password != null && !password.isEmpty();
    }
}

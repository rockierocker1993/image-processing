package id.rockierocker.imageprocessing.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration manager for loading application properties
 */
public class AppConfig {

    private static final Properties properties = new Properties();
    private static final String DEFAULT_PROPERTIES_FILE = "application.properties";
    private static final String PROFILE_KEY = "app.profile";
    private static final String PROFILE_ENV_KEY = "APP_PROFILE";

    static {
        loadProperties();
    }

    /**
     * Load properties with profile support
     * Priority: application-{profile}.properties > application.properties
     */
    private static void loadProperties() {
        // First, load default properties
        loadPropertiesFromFile(DEFAULT_PROPERTIES_FILE);

        // Check for active profile from system property or environment variable
        String activeProfile = System.getProperty(PROFILE_KEY);
        if (activeProfile == null || activeProfile.trim().isEmpty()) {
            activeProfile = System.getenv(PROFILE_ENV_KEY);
        }
        if (activeProfile == null || activeProfile.trim().isEmpty()) {
            activeProfile = properties.getProperty(PROFILE_KEY);
        }

        // If profile is specified, load profile-specific properties (overrides default)
        if (activeProfile != null && !activeProfile.trim().isEmpty()) {
            String profilePropertiesFile = "application-" + activeProfile.trim() + ".properties";
            System.out.println("Loading profile: " + activeProfile);
            loadPropertiesFromFile(profilePropertiesFile);
        }
    }

    /**
     * Load properties from a specific file
     */
    private static void loadPropertiesFromFile(String filename) {
        try (InputStream input = AppConfig.class.getClassLoader()
                .getResourceAsStream(filename)) {
            if (input != null) {
                properties.load(input);
                System.out.println("Loaded configuration from: " + filename);
            } else if (!filename.equals(DEFAULT_PROPERTIES_FILE)) {
                System.err.println("Warning: Could not load " + filename + ". Using defaults.");
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load " + filename + ". Error: " + e.getMessage());
        }
    }

    /**
     * Get property value with default fallback
     */
    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Get property value
     */
    public static String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * Get integer property value with default fallback
     */
    public static int getIntProperty(String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value != null) {
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException e) {
                System.err.println("Warning: Invalid integer value for " + key + ". Using default.");
            }
        }
        return defaultValue;
    }

    /**
     * Get boolean property value with default fallback
     */
    public static boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        if (value != null) {
            return Boolean.parseBoolean(value.trim());
        }
        return defaultValue;
    }

    /**
     * Get the current active profile
     */
    public static String getActiveProfile() {
        String activeProfile = System.getProperty(PROFILE_KEY);
        if (activeProfile == null || activeProfile.trim().isEmpty()) {
            activeProfile = System.getenv(PROFILE_ENV_KEY);
        }
        if (activeProfile == null || activeProfile.trim().isEmpty()) {
            activeProfile = properties.getProperty(PROFILE_KEY);
        }
        return activeProfile != null ? activeProfile.trim() : null;
    }

    /**
     * Reload properties (useful for testing or runtime profile changes)
     */
    public static void reload() {
        properties.clear();
        loadProperties();
    }

    /**
     * Set property programmatically (for testing purposes)
     */
    public static void setProperty(String key, String value) {
        properties.setProperty(key, value);
    }
}


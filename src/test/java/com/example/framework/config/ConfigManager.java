package com.example.framework.config;

import com.example.framework.context.TenantContext;

import java.io.InputStream;
import java.util.Properties;

public final class ConfigManager {
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream in = ConfigManager.class.getClassLoader()
                .getResourceAsStream("config/qa.properties")) {
            if (in == null) throw new IllegalStateException("config/qa.properties not found");
            PROPERTIES.load(in);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private ConfigManager() {}

    /** Precedence: environment variable, JVM property, active tenant XML, qa.properties. */
    public static String get(String key) {
        String envKey = key.toUpperCase().replace('.', '_').replace('-', '_');
        String env = System.getenv(envKey);
        if (env != null && !env.isBlank()) return env;
        String system = System.getProperty(key);
        if (system != null && !system.isBlank()) return system;
        String tenantValue = TenantContext.configValue(key);
        if (tenantValue != null && !tenantValue.isBlank()) return tenantValue;
        return PROPERTIES.getProperty(key);
    }

    public static String get(String key, String defaultValue) {
        String value = get(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    public static int getInt(String key) { return Integer.parseInt(get(key)); }
    public static boolean getBoolean(String key) { return Boolean.parseBoolean(get(key)); }
}

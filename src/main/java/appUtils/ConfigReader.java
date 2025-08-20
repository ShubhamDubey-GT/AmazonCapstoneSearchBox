package appUtils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigReader {
    private static final Properties props = new Properties();

    static {
        try (FileInputStream fis = new FileInputStream("src/test/resources/config.properties")) {
            props.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public static String get(String key) { return props.getProperty(key); }
    public static int getInt(String key, int def) {
        try { return Integer.parseInt(props.getProperty(key)); } catch (Exception e) { return def; }
    }
    public static boolean getBool(String key, boolean def) {
        String v = props.getProperty(key);
        if (v == null) return def;
        return v.equalsIgnoreCase("true") || v.equalsIgnoreCase("yes");
    }
}

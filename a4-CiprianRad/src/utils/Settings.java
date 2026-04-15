package utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class Settings {
    private static Settings instance;
    private final Properties properties = new Properties();

    private Settings() {
        try {
            Path settingsPath = Path.of("a4-CiprianRad/src/settings.properties");

            if (!Files.exists(settingsPath)) {
                settingsPath = Path.of("src/settings.properties");
            }

            if (Files.exists(settingsPath)) {
                try (FileInputStream fis = new FileInputStream(settingsPath.toFile())) {
                    properties.load(fis);
                }
            } else {
                System.out.println(" Warning: settings.properties not found. Using hardcoded defaults.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static synchronized Settings getInstance() {
        if (instance == null) {
            instance = new Settings();
        }
        return instance;
    }

    public String getRepositoryType() {
        return properties.getProperty("Repository", "memory");
    }

    public String getProductsPath() {
        return properties.getProperty("Products", "a4-CiprianRad/src/data/products.txt");
    }

    public String getOrdersPath() {
        return properties.getProperty("Orders", "a4-CiprianRad/src/data/orders.txt");
    }

    public String getDatabasePath() {
        return properties.getProperty("Database", "a4-CiprianRad/src/data/store.db");
    }

    public String getAppType() {
        return properties.getProperty("AppType", "CLI");
    }
}

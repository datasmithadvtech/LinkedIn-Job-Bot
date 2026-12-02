package com.linkedinjobbot;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Loads LinkedIn credentials from the local, git-ignored config/linkedin.properties file. */
public record LinkedInConfig(String email, String password) {
    private static final Path CONFIG_PATH = Path.of("config", "linkedin.properties");

    public static LinkedInConfig load() throws IOException {
        if (!Files.isRegularFile(CONFIG_PATH)) {
            throw new IOException("LinkedIn config file not found: " + CONFIG_PATH.toAbsolutePath()
                    + ". Copy config/linkedin.properties.example to config/linkedin.properties and set your credentials.");
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(CONFIG_PATH)) {
            properties.load(input);
        }

        return new LinkedInConfig(
                required(properties, "linkedin.email"),
                required(properties, "linkedin.password")
        );
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank() || value.startsWith("YOUR_")) {
            throw new IllegalStateException("Set " + key + " in " + CONFIG_PATH + " before running the application.");
        }
        return value;
    }
}

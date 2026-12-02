package com.linkedinjobbot;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Loads LinkedIn credentials and search filters from local config/linkedin.properties. */
public record LinkedInConfig(String email, String password, List<FilterData> filters) {
    private static final Path CONFIG_PATH = Path.of("config", "linkedin.properties");
    private static final Pattern KEYWORD_KEY = Pattern.compile("^filter[.]([0-9]+)[.]keyword$");

    public LinkedInConfig {
        filters = List.copyOf(filters);
    }

    public static LinkedInConfig load() throws IOException {
        if (!Files.isRegularFile(CONFIG_PATH)) {
            throw new IOException("Config file not found: " + CONFIG_PATH.toAbsolutePath()
                    + ". Copy config/linkedin.properties.example to config/linkedin.properties and edit it.");
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(CONFIG_PATH)) {
            properties.load(input);
        }

        TreeSet<Integer> filterNumbers = new TreeSet<>();
        for (String key : properties.stringPropertyNames()) {
            Matcher matcher = KEYWORD_KEY.matcher(key);
            if (matcher.matches()) {
                filterNumbers.add(Integer.parseInt(matcher.group(1)));
            }
        }

        List<FilterData> filters = new ArrayList<>();
        for (int number : filterNumbers) {
            String prefix = "filter." + number + ".";
            FilterData filter = new FilterData();
            filter.setKeyword(required(properties, prefix + "keyword"));
            filter.setLocation(required(properties, prefix + "location"));
            filter.setExperienceLevel(properties.getProperty(prefix + "experienceLevel", ""));
            filter.setJobType(properties.getProperty(prefix + "jobType", ""));
            filter.setCompanyName(properties.getProperty(prefix + "companyName", ""));
            filter.setRemoteType(properties.getProperty(prefix + "remoteType", ""));
            filters.add(filter);
        }

        if (filters.isEmpty()) {
            throw new IllegalStateException("Add at least one filter using filter.1.keyword and filter.1.location in " + CONFIG_PATH + ".");
        }

        return new LinkedInConfig(
                required(properties, "linkedin.email"),
                required(properties, "linkedin.password"),
                filters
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

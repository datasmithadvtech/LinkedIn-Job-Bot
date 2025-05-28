package com.linkedinjobbot;

public class JobData {
    private String title;
    private String company;
    private String location;
    private String description;
    // Add other fields you might want to extract, e.g., URL

    public JobData(String title, String company, String location, String description) {
        this.title = title;
        this.company = company;
        this.location = location;
        this.description = description;
    }

    // Getters
    public String getTitle() {
        return title;
    }

    public String getCompany() {
        return company;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    // You can add setters if needed, but for immutable data, they might not be necessary
}
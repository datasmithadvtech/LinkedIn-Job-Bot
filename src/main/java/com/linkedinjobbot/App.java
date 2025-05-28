package com.linkedinjobbot;

import com.linkedinjobbot.auth.LinkedInAuthenticator; // New import
import com.linkedinjobbot.driver.WebDriverManager;   // New import
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;
import org.openqa.selenium.TimeoutException; // Important for catching specific Selenium timeouts

public class App {
    public static void main(String[] args) {
        // Initialize WebDriverManager and Authenticator outside the loop
        // so that the WebDriver can be managed for all searches.
        WebDriverManager webDriverManager = null;
        LinkedInAuthenticator authenticator = null;
        LinkedInJobSearcher searcher = null; // Declare here to be accessible in finally or outer scope if needed

        try {
            List<FilterData> filtersList = GoogleSheetsService.readFiltersFromSheet();

            // Initialize WebDriverManager and Authenticator once
            webDriverManager = new WebDriverManager();
            authenticator = new LinkedInAuthenticator(webDriverManager);

            // Login once before starting the job search loop
            // Assuming all filters use the same login credentials for simplicity
            if (!filtersList.isEmpty()) {
                FilterData firstFilter = filtersList.get(0); // Use credentials from the first filter
                authenticator.login(firstFilter.getEmail(), firstFilter.getPassword());
            } else {
                System.out.println("No filters found to process.");
                return; // Exit if no filters
            }

            for (FilterData filter : filtersList) {
                System.out.println("🔍 Searching Start for " + filter.getKeyword() + " at " + filter.getLocation());

                // LinkedInJobSearcher now takes webDriverManager in its constructor
                searcher = new LinkedInJobSearcher(webDriverManager);

                try {
                    searcher.searchJobs(
                            filter.getKeyword(),
                            filter.getLocation()
                    );
                    System.out.println("✔ Initial search and results page loaded.");

                    // Apply filters (these methods are still in LinkedInJobSearcher)
                    searcher.applyAllFilters(
                            filter.getExperienceLevel(),
                            filter.getJobType(),
                            filter.getCompanyName(),
                            filter.getRemoteType()
                    );
                    System.out.println("✔ Applied all specified filters.");

                    // JobDescriptionExtractor still depends on the WebDriver
                    JobDescriptionExtractor extractor = new JobDescriptionExtractor(webDriverManager.getDriver());
                    extractor.saveJobDescriptionsToCSV(10, "job_descriptions.csv");

                } catch (TimeoutException e) {
                    System.err.println("❌ Initial job search (keyword/location) timed out for: " + filter.getKeyword() + " at " + filter.getLocation());
                    System.err.println("It's possible no results were found or the page took too long to load. Skipping to next search.");
                    // No need to close/reopen browser here, as we are reusing the same driver
                    // for sequential searches. If you want a fresh browser on *each* timeout,
                    // you would need to add webDriverManager.closeDriver(); then re-initialize
                    // webDriverManager and authenticator, but this is less efficient.
                    continue; // Skip to the next filter if search fails
                } catch (RuntimeException e) {
                    System.err.println("❌ An unexpected runtime error occurred during search or filter application for: " + filter.getKeyword() + " at " + filter.getLocation() + ": " + e.getMessage());
                    e.printStackTrace();
                    continue; // Skip to the next filter if other errors occur
                }
            }
        } catch (IOException | GeneralSecurityException e) {
            System.err.println("❌ There is an error while starting the application: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Ensure the browser is closed when all searches are done or an error occurs
            if (webDriverManager != null) {
                webDriverManager.closeDriver();
            }
            System.out.println("✔ All searches completed or an error occurred. Browser closed.");
        }
    }
}


//package com.linkedinjobbot;
//
//import org.openqa.selenium.By;
//import org.openqa.selenium.support.ui.ExpectedConditions;
//import org.openqa.selenium.support.ui.WebDriverWait;
//import org.openqa.selenium.TimeoutException;
//import java.io.IOException;
//import java.security.GeneralSecurityException;
//import java.time.Duration;
//import java.util.List;
//import com.linkedinjobbot.auth.LinkedInAuthenticator; // New import
//import com.linkedinjobbot.driver.WebDriverManager;   // New import
//import org.openqa.selenium.TimeoutException;
//
//
//public class App {
//    public static void main(String[] args) {
//        LinkedInJobSearcher searcher = null;
//        try {
//            List<FilterData> filtersList = GoogleSheetsService.readFiltersFromSheet();
//
//            for (FilterData filter : filtersList) {
//                System.out.println("🔍 Searching Start for " + filter.getKeyword() + " at " + filter.getLocation());
//                searcher = new LinkedInJobSearcher();
//
//                searcher.login(filter.getEmail(), filter.getPassword());
//
//                try {
//                    // Perform the initial job search (only keyword and location)
//                    // This method now internally waits for the results page to load
//                    searcher.searchJobs(
//                            filter.getKeyword(),
//                            filter.getLocation()
//                    );
//                    System.out.println("✔ Initial search and results page loaded.");
//                } catch (TimeoutException e) {
//                    System.err.println("❌ Initial job search (keyword/location) timed out for: " + filter.getKeyword() + " at " + filter.getLocation());
//                    System.err.println("It's possible no results were found or the page took too long to load. Skipping to next search.");
//                    searcher.close();
//                    continue; // Skip to the next filter in the list
//                } catch (RuntimeException e) { // Catch other runtime exceptions re-thrown from searchJobs
//                    System.err.println("❌ An unexpected error occurred during initial job search for: " + filter.getKeyword() + " at " + filter.getLocation() + ": " + e.getMessage());
//                    e.printStackTrace(); // Print full stack trace for debugging unexpected errors
//                    searcher.close();
//                    continue; // Skip to the next filter
//                }
//
//                // --- Now, apply the additional filters on the search results page ---
//                searcher.applyAllFilters(
//                        filter.getExperienceLevel(),
//                        filter.getJobType(),
//                        filter.getCompanyName(),
//                        filter.getRemoteType()
//                );
//
//                // If results loaded and filters applied, proceed to extract job descriptions
//                JobDescriptionExtractor extractor = new JobDescriptionExtractor(searcher.getDriver());
//                extractor.saveJobDescriptionsToCSV(10, "job_descriptions.csv"); // Save up to 10 job descriptions
//
//                System.out.println("✔ Search and extraction complete. Press Enter to close the browser...");
//                new java.util.Scanner(System.in).nextLine(); // Wait for user input to close browser
//
//                searcher.close(); // Close browser for current filter
//            }
//        } catch (IOException | GeneralSecurityException e) {
//            System.err.println("❌ There is an error while starting the bot: " + e.getMessage());
//            e.printStackTrace();
//        } finally {
//            if (searcher != null) {
//                searcher.close();
//            }
//        }
//    }
//}
//

package com.linkedinjobbot;

import com.linkedinjobbot.auth.LinkedInAuthenticator;
import com.linkedinjobbot.driver.WebDriverManager;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;
import org.openqa.selenium.TimeoutException;

public class App {
    public static void main(String[] args) {
        WebDriverManager webDriverManager = null;

        try {
            LinkedInConfig credentials = LinkedInConfig.load();
            List<FilterData> filtersList = GoogleSheetsService.readFiltersFromSheet();
            if (filtersList.isEmpty()) {
                System.out.println("No filters found to process.");
                return;
            }

            webDriverManager = new WebDriverManager();
            LinkedInAuthenticator authenticator = new LinkedInAuthenticator(webDriverManager);
            authenticator.login(credentials.email(), credentials.password());

            for (FilterData filter : filtersList) {
                System.out.println("🔍 Searching Start for " + filter.getKeyword() + " at " + filter.getLocation());
                LinkedInJobSearcher searcher = new LinkedInJobSearcher(webDriverManager);

                try {
                    searcher.searchJobs(filter.getKeyword(), filter.getLocation());
                    System.out.println("✔ Initial search and results page loaded.");
                    searcher.applyAllFilters(
                            filter.getExperienceLevel(),
                            filter.getJobType(),
                            filter.getCompanyName(),
                            filter.getRemoteType()
                    );
                    System.out.println("✔ Applied all specified filters.");

                    JobDescriptionExtractor extractor = new JobDescriptionExtractor(webDriverManager.getDriver());
                    extractor.saveJobDescriptionsToCSV(10, "job_descriptions.csv");
                } catch (TimeoutException e) {
                    System.err.println("❌ Search timed out for: " + filter.getKeyword() + " at " + filter.getLocation());
                } catch (RuntimeException e) {
                    System.err.println("❌ Search failed for " + filter.getKeyword() + ": " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } catch (IOException | GeneralSecurityException e) {
            System.err.println("❌ Could not start the application: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (webDriverManager != null) {
                webDriverManager.closeDriver();
            }
            System.out.println("✔ Searches completed or an error occurred. Browser closed.");
        }
    }
}

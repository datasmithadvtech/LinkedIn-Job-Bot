package com.linkedinjobbot;

import com.linkedinjobbot.driver.WebDriverManager; // Import the new WebDriverManager
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration; // Keep Duration for Thread.sleep calls if needed
import java.util.List;
import java.util.NoSuchElementException;
import org.openqa.selenium.TimeoutException;


public class LinkedInJobSearcher {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Constructor now takes WebDriverManager to get driver and wait instances
    public LinkedInJobSearcher(WebDriverManager webDriverManager) {
        this.driver = webDriverManager.getDriver();
        this.wait = webDriverManager.getWait();
    }

    /**
     * Performs the initial job search by navigating to the jobs page,
     * entering the keyword and location, and submitting the search.
     * This method will wait until the job search results page has loaded.
     */
    public void searchJobs(String keyword, String location) throws TimeoutException, RuntimeException {
        try {
            // Navigate to jobs page
            driver.get("https://www.linkedin.com/jobs/");

            // Wait for the keyword search input to be visible and clickable on the jobs page
            WebElement keywordField = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("input[aria-label='Search by title, skill, or company']")
            ));

            keywordField.clear();
            keywordField.sendKeys(keyword);
            Thread.sleep(500); // Small pause after typing keyword

            // Locate and interact with location field
            WebElement locationField = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("input[aria-label='City, state, or zip code']")
            ));

            // --- MORE ROBUST CLEARING FOR LOCATION FIELD ---
            locationField.sendKeys(Keys.COMMAND + "a"); // Select all text (Cmd+A for Mac)
            Thread.sleep(100);
            locationField.sendKeys(Keys.DELETE); // Delete selected text
            Thread.sleep(100);
            locationField.clear();
            Thread.sleep(100);

            locationField.sendKeys(location);
            // Added longer pause after typing location to allow suggestions to appear and LinkedIn to process input
            Thread.sleep(1000);

            // Sending Keys.RETURN directly to the location field to trigger the search
            locationField.sendKeys(Keys.RETURN);
            System.out.println("✔ Sent RETURN key to location field to initiate search.");
            // Added pause after pressing return to allow page to start loading
            Thread.sleep(2000);

            // --- IMPORTANT: Wait for the search results to appear AFTER submitting search ---
            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".jobs-search-results-list")));
            wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector(".jobs-search-results__list-item")));

            System.out.println("✔ Initial search performed and results page loaded for: " + keyword + " at " + location);

        } catch (TimeoutException e) {
            System.err.println("❌ Timeout during initial job search for '" + keyword + "' at '" + location + "'. Results page did not load in time: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("❌ An unexpected error occurred during initial job search: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed initial job search: " + e.getMessage(), e);
        }
    }

    /**
     * Applies all specified filters to the job search results page.
     * This method should be called AFTER the initial search has loaded results.
     */
    public void applyAllFilters(String experienceLevel, String jobType, String companyName, String remoteType) {
        try {
            System.out.println("Applying additional filters...");

            if (experienceLevel != null && !experienceLevel.isEmpty()) {
                applyGenericFilter("Experience Level", experienceLevel);
            }
            if (jobType != null && !jobType.isEmpty()) {
                applyGenericFilter("Job Type", jobType);
            }
            if (companyName != null && !companyName.isEmpty()) {
                applyCompanyFilter(companyName);
            }
            if (remoteType != null && !remoteType.isEmpty()) {
                // Assuming "On-site/Remote" is the label for the filter button
                applyGenericFilter("On-site/Remote", remoteType);
            }
            System.out.println("✔ All specified filters applied.");
        } catch (Exception e) {
            System.err.println("❌ Error applying all filters: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void applyGenericFilter(String filterTitle, String value) {
        try {
            System.out.println("Attempting to apply filter: " + filterTitle + " with value: " + value);

            // Click the filter button, ensuring it's clickable and contains the filterTitle
            // Using a broader search for the filter button to match various LinkedIn layouts
            WebElement filterButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(@aria-label, '" + filterTitle + " filter')] | //button[contains(@data-tracking-control-name, 'experience_level_filter') and contains(., '" + filterTitle + "')] | //button[contains(@data-tracking-control-name, 'job_type_filter') and contains(., '" + filterTitle + "')] | //button[contains(@data-tracking-control-name, 'remote_type_filter') and contains(., '" + filterTitle + "')]")
            ));
            filterButton.click();

            // Wait for the filter option to be clickable within the modal/dropdown
            WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[contains(@id, 'filter-facet-') or contains(@class, 'artdeco-modal-content')]//label[contains(., '" + value + "')] | //div[contains(@id, 'filter-facet-') or contains(@class, 'artdeco-modal-content')]//input[@type='checkbox' and @aria-label='" + value + "']/following-sibling::label")
            ));
            option.click();

            // Click "Show results" or "Apply" button within the active filter modal
            WebElement applyButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[contains(@id, 'filter-facet-') or contains(@class, 'artdeco-modal-content')]//button[span[text()='Show results'] or span[text()='Apply']]")
            ));
            applyButton.click();

            System.out.println("✔ Applied filter: " + filterTitle + " = " + value);
            Thread.sleep(2000); // Small pause for results to load

        } catch (TimeoutException e) {
            System.err.println("⚠️ Timeout applying filter '" + filterTitle + "': " + e.getMessage() + ". Skipping.");
        } catch (NoSuchElementException e) {
            System.err.println("⚠️ Filter option '" + value + "' not found for '" + filterTitle + "'. Skipping.");
        } catch (Exception e) {
            System.err.println("❌ Error applying filter '" + filterTitle + "': " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void applyCompanyFilter(String companyName) {
        try {
            System.out.println("Attempting to apply Company filter with value: " + companyName);

            // Click the "Company" filter button
            WebElement companyFilterButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(@aria-label, 'Company filter')]")
            ));
            companyFilterButton.click();

            // Wait for the company input field within the filter modal
            WebElement companyInput = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//input[@placeholder='Add a company' or @aria-label='Add a company']")
            ));
            companyInput.sendKeys(companyName);
            Thread.sleep(1000); // Give time for suggestions to appear

            // Press Enter to select the company (assuming it's a direct input or first suggestion)
            companyInput.sendKeys(Keys.RETURN);
            Thread.sleep(1000);

            // Click "Show results" or "Apply" button within the active filter modal
            WebElement applyButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[contains(@id, 'filter-facet-') or contains(@class, 'artdeco-modal-content')]//button[span[text()='Show results'] or span[text()='Apply']]")
            ));
            applyButton.click();

            System.out.println("✔ Applied Company filter: " + companyName);
            Thread.sleep(2000); // Small pause for results to load

        } catch (TimeoutException e) {
            System.err.println("⚠️ Timeout applying Company filter: " + e.getMessage() + ". Skipping.");
        } catch (NoSuchElementException e) {
            System.err.println("⚠️ Company filter option '" + companyName + "' not found. Skipping.");
        } catch (Exception e) {
            System.err.println("❌ Error applying Company filter: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


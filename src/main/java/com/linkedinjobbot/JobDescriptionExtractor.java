package com.linkedinjobbot;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class JobDescriptionExtractor {

    private WebDriver driver;
    private WebDriverWait wait;

    public JobDescriptionExtractor(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15)); // Wait for up to 15 seconds
    }
    // Last Edit by Chat Gpt
    public List<JobDescription> extractJobDescriptions(int numberOfJobsToExtract){
        List<JobDescription> jobList = new ArrayList<>();
        return jobList;
    }
    //End

    public void saveJobDescriptionsToCSV(int numberOfJobsToExtract, String filename) {
        System.out.println("Extracting job descriptions...");
        try (FileWriter writer = new FileWriter(filename)) {
            writer.append("Job Title,Company,Location,Job URL\n"); // CSV header

            int extractedCount = 0;
            // A set to store URLs of extracted jobs to avoid duplicates if scrolling back and forth
            java.util.Set<String> extractedJobUrls = new java.util.HashSet<>();

            // Find the main jobs search results list container
            // This is crucial for scrolling
            WebElement jobsListContainer = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector(".jobs-search-results-list")
            ));

            while (extractedCount < numberOfJobsToExtract) {
                // Get all visible job list items in the current view
                List<WebElement> jobListings = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.cssSelector(".jobs-search-results__list-item")
                ));

                boolean scrolled = false;
                for (WebElement jobListing : jobListings) {
                    if (extractedCount >= numberOfJobsToExtract) {
                        break; // Stop if we've extracted enough jobs
                    }

                    try {
                        // Click on the job listing to load its details (if not already selected)
                        // Ensure the job listing is clickable
                        wait.until(ExpectedConditions.elementToBeClickable(jobListing)).click();
                        Thread.sleep(1000); // Small pause to allow details to load

                        // Extract details from the job details panel
                        // Wait for job title in the detail pane
                        WebElement jobTitleElement = wait.until(ExpectedConditions.presenceOfElementLocated(
                                By.cssSelector(".jobs-unified-top-card__title")
                        ));
                        String jobTitle = jobTitleElement.getText().replace(",", ";"); // Replace comma to avoid CSV issues

                        // Wait for company name
                        WebElement companyElement = wait.until(ExpectedConditions.presenceOfElementLocated(
                                By.cssSelector(".jobs-unified-top-card__company-name")
                        ));
                        String companyName = companyElement.getText().replace(",", ";");

                        // Wait for location
                        WebElement locationElement = wait.until(ExpectedConditions.presenceOfElementLocated(
                                By.cssSelector(".jobs-unified-top-card__job-insight:first-of-type") // Often the first insight element
                        ));
                        String location = locationElement.getText().replace(",", ";");

                        // Get the current URL of the job post
                        String jobUrl = driver.getCurrentUrl();

                        // Only write if this URL hasn't been extracted before
                        if (extractedJobUrls.add(jobUrl)) {
                            writer.append(jobTitle).append(",");
                            writer.append(companyName).append(",");
                            writer.append(location).append(",");
                            writer.append(jobUrl).append("\n");
                            extractedCount++;
                            System.out.println("Extracted: " + jobTitle + " at " + companyName + " (" + extractedCount + "/" + numberOfJobsToExtract + ")");
                        }

                    } catch (Exception e) {
                        System.err.println("❌ Error extracting details for a job listing: " + e.getMessage());
                        // Continue to the next job listing if one fails
                    }
                }

                // Scroll down the jobs list container to load more jobs
                if (extractedCount < numberOfJobsToExtract) {
                    try {
                        // Scroll using JavaScript
                        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                                "arguments[0].scrollTop = arguments[0].scrollHeight", jobsListContainer);
                        Thread.sleep(2000); // Wait for new content to load after scrolling
                        scrolled = true;
                    } catch (Exception e) {
                        System.err.println("❌ Error scrolling jobs list: " + e.getMessage());
                        break; // Exit loop if scrolling fails
                    }
                }

                // If no new jobs were loaded after scrolling, or if we scrolled but found no new jobs, break to avoid infinite loop
                if (!scrolled && extractedCount < numberOfJobsToExtract && jobListings.size() > 0 && extractedJobUrls.size() == jobListings.size()) {
                    System.out.println("Reached end of scrollable jobs or no new jobs loaded after scroll.");
                    break;
                }
            }

            if (extractedCount == 0) {
                System.out.println("No job descriptions extracted to save.");
            } else {
                System.out.println("✔ Successfully extracted " + extractedCount + " job descriptions to " + filename);
            }

        } catch (IOException e) {
            System.err.println("❌ Error writing to CSV file: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Error in job description extraction process: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


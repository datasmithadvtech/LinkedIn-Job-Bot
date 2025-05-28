package com.linkedinjobbot.driver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class WebDriverManager {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);

    public WebDriverManager() {
        // Constructor is empty as driver is initialized on demand
    }

    public WebDriver getDriver() {
        if (driver == null) {
            System.setProperty("webdriver.chrome.driver", "/usr/local/bin/chromedriver"); // Or the correct path to your chromedriver

            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized"); // Maximize browser window
            // options.addArguments("--headless"); // Uncomment for headless mode (no browser UI)
            // options.addArguments("--disable-gpu"); // Required for headless on some systems
            // options.addArguments("--no-sandbox"); // Required for headless in some environments

            driver = new ChromeDriver(options);
            wait = new WebDriverWait(driver, DEFAULT_TIMEOUT);
            System.out.println("✔ Browser opened and WebDriver initialized.");
        }
        return driver;
    }

    public WebDriverWait getWait() {
        if (wait == null) {
            // Ensure driver is initialized first if wait is requested before driver
            getDriver();
        }
        return wait;
    }

    public void closeDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
            wait = null; // Clear wait object as well
            System.out.println("✔ Browser closed.");
        }
    }
}
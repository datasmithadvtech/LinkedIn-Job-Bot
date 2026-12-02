package com.linkedinjobbot.driver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class WebDriverManager {

    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);
    private static final String DEFAULT_CHROME_CANARY_BINARY =
            "/Applications/Google Chrome Canary.app/Contents/MacOS/Google Chrome Canary";
    private static final String CHROME_BINARY_PROPERTY = "linkedin.chrome.binary";

    private WebDriver driver;
    private WebDriverWait wait;

    public WebDriver getDriver() {
        if (driver == null) {
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");

            String chromeBinary = System.getProperty(
                    CHROME_BINARY_PROPERTY,
                    DEFAULT_CHROME_CANARY_BINARY
            );
            options.setBinary(chromeBinary);

            driver = new ChromeDriver(options);
            wait = new WebDriverWait(driver, DEFAULT_TIMEOUT);
            System.out.println("Chrome Canary opened and WebDriver initialized.");
        }
        return driver;
    }

    public WebDriverWait getWait() {
        if (wait == null) {
            getDriver();
        }
        return wait;
    }

    public void closeDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
            wait = null;
            System.out.println("Browser closed.");
        }
    }
}

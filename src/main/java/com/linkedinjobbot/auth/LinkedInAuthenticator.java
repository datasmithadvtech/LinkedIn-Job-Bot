package com.linkedinjobbot.auth;

import com.linkedinjobbot.driver.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LinkedInAuthenticator {

    private final WebDriverManager webDriverManager;
    private WebDriver driver;
    private WebDriverWait wait;

    public LinkedInAuthenticator(WebDriverManager webDriverManager) {
        this.webDriverManager = webDriverManager;
        this.driver = webDriverManager.getDriver();
        this.wait = webDriverManager.getWait();
    }

    public void login(String email, String password) {
        driver.get("https://www.linkedin.com/login");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("username"))).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.xpath("//button[@type='submit']")).click();
        System.out.println("✔ Logged in to LinkedIn.");
        // Add a wait to ensure login is complete and homepage loads
        wait.until(ExpectedConditions.urlContains("feed")); // Or any other reliable element on the dashboard
    }
}
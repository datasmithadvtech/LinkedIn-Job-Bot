package com.linkedinjobbot;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LinkedInLogin {
    public static void login(WebDriver driver, String email, String password) {
        driver.get("https://www.linkedin.com/login");
        driver.findElement(By.id("username")).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.xpath("//button[@type='submit']")).click();
    }
}

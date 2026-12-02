package com.github.github;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoginV2Test {

    WebDriver driver;
    WebDriverWait wait;

    String url = "https://dev.odr.sama.live/login";
    String email = "priyanka@sama.live";
    String password = System.getProperty("validPass");   // from GitHub secret or Eclipse VM argument

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();

        if (System.getenv("CI") != null) {
            // GitHub Actions (Linux, no screen)
            System.setProperty("webdriver.chrome.driver",
                    System.getenv("CHROMEWEBDRIVER") + "/chromedriver");
            options.addArguments("--headless=new", "--no-sandbox",
                    "--disable-dev-shm-usage", "--window-size=1920,1080");
        } else {
            // Your Windows PC
            options.setBinary("D:\\software\\chrome-win64\\chrome.exe");
            System.setProperty("webdriver.chrome.driver",
                    "D:\\software\\chromedriver-win64\\chromedriver.exe");
        }

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        driver.get(url);
    }

    @Test(priority = 1)
    public void validLogin() {
        Assert.assertNotNull(password, "Password not provided (-DvalidPass)");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys(email);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Login with Password']"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password"))).sendKeys(password);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@type='submit' and normalize-space()='Login']"))).click();

        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
        Assert.assertFalse(driver.getCurrentUrl().contains("/login"), "Login failed");
        System.out.println("Login successful -> " + driver.getCurrentUrl());
    }

    @Test(priority = 2)
    public void invalidLogin() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys(email);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Login with Password']"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password"))).sendKeys("WrongPass@123");
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@type='submit' and normalize-space()='Login']"))).click();

        String error = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div[role='status']"))).getText();
        System.out.println("Error shown: " + error);

        Assert.assertTrue(error.toLowerCase().contains("invalid username or password"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
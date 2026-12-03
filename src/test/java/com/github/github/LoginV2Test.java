package com.github.github;

import java.time.Duration;   // CHANGED: was java.util.concurrent.TimeUnit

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
    String password = System.getProperty("validPass");   // VM argument: -DvalidPass=YourPassword

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();

        if (System.getenv("CI") != null) {
            // Running on GitHub Actions (Linux, no screen)
            System.setProperty("webdriver.chrome.driver",
                    System.getenv("CHROMEWEBDRIVER") + "/chromedriver");
            options.addArguments("--headless=new", "--no-sandbox",
                    "--disable-dev-shm-usage", "--window-size=1920,1080");
        } else {
            // Running on your Windows PC
            options.setBinary("D:\\software\\chrome-win64\\chrome.exe");
            System.setProperty("webdriver.chrome.driver",
                    "D:\\software\\chromedriver-win64\\chromedriver.exe");
        }

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));   // CHANGED
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));             // CHANGED
        driver.get(url);
    }
 // ---------- Test 1: wrong password (Correct Email and Incorrect Password)----------
    @Test(priority = 1)
    public void invalidpass() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys("priyanka@sama.live");
        System.out.println("Send valid email");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@type='submit']"))).click();   // CHANGED
        System.out.println("Login with Password");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password"))).sendKeys("WrongPass@123");
        System.out.println("Send invalid password");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@type='submit' and normalize-space()='Login']"))).click();
        System.out.println("click login");

        // Error message appears as a popup (toast)
        String error = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div[role='status']"))).getText();
        System.out.println("Error shown: " + error);

        Assert.assertTrue(error.toLowerCase().contains("invalid username or password"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"));
    }
    
 // ---------- Test 2: wrong Email (Inorrect Email and Correct Password)----------
    @Test(priority = 2)
    public void invalidemail() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys("priya@sama.in");
        System.out.println("Send invalid email");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@type='submit']"))).click();   // CHANGED
        System.out.println("Login with Password");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password"))).sendKeys("password");   // CHANGED
        System.out.println("Send valid password");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@type='submit' and normalize-space()='Login']"))).click();
        System.out.println("click login");

        // Error message appears as a popup (toast)
        String error = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div[role='status']"))).getText();
        System.out.println("Error shown: " + error);

        Assert.assertTrue(error.toLowerCase().contains("invalid username or password"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"));
    }

 // ---------- Test 3: wrong login (Incorrect Email and Incorrect Password)----------
    @Test(priority = 3)   // CHANGED: was 1 (duplicate of Test 1)
    public void invalidLogin() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys("priyanka@in.live");
        System.out.println("Send invalid email");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@type='submit']"))).click();   // CHANGED
        System.out.println("Login with Password");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password"))).sendKeys("WrongPass@123");
        System.out.println("Send invalid password");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@type='submit' and normalize-space()='Login']"))).click();
        System.out.println("click login");

        // Error message appears as a popup (toast)
        String error = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div[role='status']"))).getText();
        System.out.println("Error shown: " + error);

        Assert.assertTrue(error.toLowerCase().contains("invalid username or password"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"));
    }
    
    // ---------- Test 4: valid login ----------
    @Test(priority = 4)
    public void validLogin() {
        // Step 1: enter email
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys("priyanka@sama.live");
        System.out.println("send email");

        // Step 2: click "Login with Password"
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@type='submit']"))).click();   // CHANGED
        System.out.println("click Login with Password");

        // Step 3: enter password
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password"))).sendKeys(password);   // CHANGED
        System.out.println("send Password");

        // Step 4: click Login
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@type='submit' and normalize-space()='Login']"))).click();
        System.out.println("Login");

        // Step 5: verify we left the login page
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
        Assert.assertFalse(driver.getCurrentUrl().contains("/login"), "Login failed");
        System.out.println("Login successful -> " + driver.getCurrentUrl());
    }

    
    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
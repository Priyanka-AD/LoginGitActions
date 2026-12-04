package com.github.github;

import java.time.Duration;   // CHANGED: was java.util.concurrent.TimeUnit
import java.util.List;                                   // NEW

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;                         // NEW
import org.openqa.selenium.TimeoutException;             // NEW
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;                   // NEW
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;

public class LoginV2Test {

    WebDriver driver;
    WebDriverWait wait;

    String url = "https://dev.odr.sama.live/login";
    String email = "priyanka@sama.live";
    String password = System.getProperty("validPass");   // VM argument: -DvalidPass=YourPassword

    // NEW: extra test data
    String mobile = System.getProperty("validMobile", "");          // optional, for Test 15
    String dummyEmail = "qa.nonexistent.user@example.com";          // OTP tests use this, so no real OTPs go to your account

    // NEW: locators used by Tests 5-15
    By usernameInput        = By.id("username");
    By continueButton       = By.xpath("//button[@type='submit' and normalize-space()='Continue']");
    By loginWithPasswordBtn = By.xpath("//button[normalize-space()='Login with Password']");
    By createAccountLink    = By.cssSelector("a[href='/create-account']");
    By passwordInput        = By.id("password");
    By loginButton          = By.xpath("//button[@type='submit' and normalize-space()='Login']");
    By loginWithOtpBtn      = By.xpath("//button[normalize-space()='Login with OTP']");
    By backArrowButton      = By.xpath("//button[.//i[contains(@class,'ph-arrow-left')]]");
    By otpInputs            = By.cssSelector("input[maxlength='1']");
    By verifyOtpButton      = By.xpath("//button[@type='submit' and normalize-space()='Verify OTP']");
    By otpSentText          = By.xpath("//*[starts-with(normalize-space(),'Enter OTP sent to')]");
    By resendOtpText        = By.xpath("//*[contains(normalize-space(),'Resend OTP')]");
    By toast                = By.cssSelector("div[role='status']");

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
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys("priyanka@in.in");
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
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password"))).sendKeys(password);
        System.out.println("Send valid password");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@type='submit' and normalize-space()='Login']"))).click();
        System.out.println("click login");
    }

    // ---------- Test 5: Continue button disabled when email is empty ----------   // NEW
    @Test(priority = 5)
    public void continueDisabledWhenEmailEmpty() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput));
        WebElement continueBtn = driver.findElement(By.xpath("//button[@data-variant='glass']"));

        System.out.println("Continue enabled (empty email): " + continueBtn.isEnabled());
try
{
        Assert.assertFalse(isButtonEnabled(continueBtn), "Continue should be disabled when email is empty");
        continueBtn.click();
} catch ( ElementNotInteractableException e) {
    System.out.println("Click blocked as expected: " + e.getClass().getSimpleName());
}
        // Type an email -> button should become enabled
        type(usernameInput, email);
        System.out.println("Continue enabled (after typing email): " + driver.findElement(continueButton).isEnabled());
        Assert.assertTrue(isButtonEnabled(driver.findElement(continueButton)),
                "Continue should be enabled after entering email");
    }
    
    

    // ---------- Test 6: Login button disabled when password is empty ----------   // NEW
    @Test(priority = 6)
    public void loginDisabledWhenPasswordEmpty() {
    	 wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys("priyanka@sama.live");
         System.out.println("send email");
         click(continueButton);
        
        WebElement loginBtn =  driver.findElement(By.xpath("//button[@data-variant='glass']"));
        System.out.println("Login enabled (empty password): " + loginBtn.isEnabled());
        Assert.assertFalse(isButtonEnabled(loginBtn), "Login should be disabled when password is empty");

        // Type a password -> button should become enabled
        type(passwordInput, "Secret123");
        System.out.println("Login enabled (after typing password): " + driver.findElement(loginButton).isEnabled());
        Assert.assertTrue(isButtonEnabled(driver.findElement(loginButton)),
                "Login should be enabled after entering password");
    }

    // ---------- Test 7: Password is masked ----------   // NEW
    @Test(priority = 7)
    public void passwordIsMasked() {
        type(usernameInput, email);
        click(continueButton);
        type(passwordInput, "Secret123");

        String type = driver.findElement(passwordInput).getAttribute("type");
        System.out.println("Password field type: " + type);
        Assert.assertEquals(type, "password", "Password must be masked");
    }

    // ---------- Test 8: Back arrow returns to email step ----------   // NEW
    @Test(priority = 8)
    public void backArrow() {
        type(usernameInput, email);
        click(continueButton);
        wait.until(ExpectedConditions.visibilityOfElementLocated(passwordInput));

        click(backArrowButton);
        System.out.println("Click back arrow");

        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput));
        Assert.assertTrue(driver.findElement(continueButton).isDisplayed(), "Should be back on email step");
        Assert.assertTrue(driver.findElements(passwordInput).isEmpty(), "Password field should be gone");
    }

    // ---------- Test 9: Enter key submits the form ----------   // NEW
    @Test(priority = 9)
    public void enterKeySubmits() {
        type(usernameInput, email);
        click(continueButton);
        type(passwordInput, "WrongPass@123");
        driver.findElement(passwordInput).sendKeys(Keys.ENTER);
        System.out.println("Press Enter");

        String error = getToastText();
        System.out.println("Error shown: " + error);
        Assert.assertTrue(error.toLowerCase().contains("invalid username or password"),
                "Enter should submit the form. Got: " + error);
    }

    // ---------- Test 10: Continue shows OTP screen ----------   // NEW
    @Test(priority = 10)
    public void otpScreen() {
        type(usernameInput, dummyEmail);
        click(continueButton);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@data-variant='link']"))).click();
        System.out.println("Request OTP");

        List<WebElement> boxes = wait.until(ExpectedConditions.numberOfElementsToBe(otpInputs, 6));
        Assert.assertEquals(boxes.size(), 6, "Should show 6 OTP boxes");
        Assert.assertTrue(driver.findElement(otpSentText).getText().contains(dummyEmail),
                "Should say OTP sent to the entered email");
        Assert.assertTrue(driver.findElement(resendOtpText).isDisplayed(), "Resend OTP timer should show");
       // Assert.assertTrue(driver.findElement(verifyOtpButton).isDisplayed(), "Verify OTP button should show");
    }

    // ---------- Test 11: Wrong OTP ----------   // NEW
    @Test(priority = 11)
    public void wrongOtp() {
        type(usernameInput, dummyEmail);
        click(continueButton);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@data-variant='link']"))).click();
        enterOtp("111111");
        click(verifyOtpButton);
        System.out.println("Submit wrong OTP");

        String error = getToastText();
        System.out.println("Error shown: " + error);
        Assert.assertFalse(error.isEmpty(), "An error message should appear");
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"), "Must stay on login page");
    }

    // ---------- Test 12: Login with OTP from password step ----------   // Should enter OTP manually
//    @Test(priority = 12)
//    public void switchToOtp() {
//        type(usernameInput, dummyEmail);
//        click(continueButton);
//        wait.until(ExpectedConditions.elementToBeClickable(
//                By.xpath("//button[@data-variant='link']"))).click();
//
//        wait.until(ExpectedConditions.numberOfElementsToBe(otpInputs, 6));
//        Assert.assertTrue(driver.findElement(verifyOtpButton).isDisplayed(), "OTP screen should open");
//    }

    // ---------- Test 13: Create one link ----------   // NEW
    @Test(priority = 13)
    public void createAccountLink() {
        // Keep trying the click for up to 10 seconds while the link is still sliding in
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .ignoring(ElementClickInterceptedException.class)
                .until(d -> {
                    d.findElement(createAccountLink).click();
                    return true;
                });
//        click(createAccountLink);
        System.out.println("Click Create one");

        wait.until(ExpectedConditions.urlContains("/create-account"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/create-account"));
    }
    

    // ---------- Test 14: Login with invalid mobile number ----------   // NEW
    @Test(priority = 15)
    public void loginWithMobile() {
    	 wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys("6789567867");
         System.out.println("Send invalid Mo.no");
         click(continueButton);

         String error = getToastText();
         System.out.println("Error shown: " + error);
         Assert.assertFalse(error.isEmpty(), "An error message should appear");
         Assert.assertTrue(driver.getCurrentUrl().contains("/login"), "Must stay on login page");
     }

    
    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // ================= NEW: helper methods =================
    private void loginWithPassword(String user, String pass) {
        type(usernameInput, user);
        click(loginWithPasswordBtn);
        type(passwordInput, pass);
        click(loginButton);
    }

    private void enterOtp(String otp) {
        List<WebElement> boxes = wait.until(ExpectedConditions.numberOfElementsToBe(otpInputs, 6));
        for (int i = 0; i < boxes.size(); i++) {
            boxes.get(i).click();
            boxes.get(i).sendKeys(String.valueOf(otp.charAt(i)));
        }
    }

    private void type(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        el.clear();
        el.sendKeys(text);
    }

    private void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    private String getToastText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(toast)).getText().trim();
    }
    
    /** True if the button can be clicked. Checks the disabled attribute and aria-disabled. */
    private boolean isButtonEnabled(WebElement button) {
        String ariaDisabled = button.getAttribute("aria-disabled");
        return button.isEnabled() && !"true".equals(ariaDisabled);
    }

    /** True if the element shows up within the given seconds. */
    private boolean appearsWithin(By locator, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.presenceOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** True if the browser leaves /login within the given seconds (login worked). */
    private boolean leftLoginPageWithin(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** True if the browser gets sent back to /login within the given seconds (session lost). */
    private boolean sentBackToLoginWithin(int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.urlContains("/login"));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }
}
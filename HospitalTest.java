
package com.test;

import java.time.Duration;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class HospitalTest {

    WebDriver driver;
    WebDriverWait wait;

    String url = "file:///" +
            System.getProperty("user.dir") +
            "/src/main/resources/Hospital.html";


    // PAUSE METHOD
    public void pause() {

        try {
            Thread.sleep(1200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }


    // BEFORE EACH TEST
    @BeforeMethod
    public void setup() {

        driver = new ChromeDriver();

        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // MANAGE WINDOW
        driver.manage().window().maximize();

        driver.get(url);

        pause();
    }


    // LOGIN HELPER
    public void validLogin() {

        driver.findElement(By.id("username"))
                .sendKeys("admin");

        pause();

        driver.findElement(By.id("password"))
                .sendKeys("1234");

        pause();

        // KEYBOARD ACTION - ENTER
        driver.findElement(By.id("password"))
                .sendKeys(Keys.ENTER);

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("dashboard")));

        pause();
    }


    // 1. VERIFY TITLE AND TEXT
    @Test(priority = 1)
    public void verifyTitleAndText() {

        Assert.assertEquals(
                driver.getTitle(),
                "City Hospital Management System");

        String heading = driver.findElement(
                By.tagName("h2")).getText();

        Assert.assertEquals(heading, "City Hospital Login");

        pause();
    }


    // 2. INVALID LOGIN
    @Test(priority = 2)
    public void invalidLoginTest() {

        driver.findElement(By.id("username"))
                .sendKeys("wrong");

        pause();

        driver.findElement(By.id("password"))
                .sendKeys("wrong");

        pause();

        // BUTTON CLICK
        driver.findElement(By.id("loginBtn")).click();

        pause();

        String error = driver.findElement(
                By.id("loginError")).getText();

        Assert.assertEquals(
                error, "Invalid Username or Password");
    }


    // 3. VALID LOGIN AND KEYBOARD ACTIONS
    @Test(priority = 3)
    public void loginAndKeyboardTest() {

        driver.findElement(By.id("username"))
                .sendKeys("wrong");

        pause();

        // CTRL + A AND CLEAR TEXT
        driver.findElement(By.id("username"))
                .sendKeys(Keys.chord(Keys.CONTROL, "a"));

        pause();

        driver.findElement(By.id("username"))
                .sendKeys("admin");

        pause();

        driver.findElement(By.id("password"))
                .sendKeys("1234");

        pause();

        // ENTER KEY
        driver.findElement(By.id("password"))
                .sendKeys(Keys.ENTER);

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("dashboard")));

        Assert.assertTrue(
                driver.findElement(By.id("dashboard")).isDisplayed());

        pause();
    }


    // 4. TEXT AND CHECKBOX TEST
    @Test(priority = 4)
    public void textAndCheckboxTest() {

        validLogin();

        // TEXT
        driver.findElement(By.id("patientName"))
                .sendKeys("Rahul Sharma");

        pause();

        Assert.assertEquals(
                driver.findElement(By.id("patientName")).getAttribute("value"),
                "Rahul Sharma");

        // CHECKBOX
        driver.findElement(By.id("labTest")).click();

        pause();

        Assert.assertTrue(
                driver.findElement(By.id("labTest")).isSelected());

        driver.findElement(By.id("xray")).click();

        pause();

        Assert.assertTrue(
                driver.findElement(By.id("xray")).isSelected());

        driver.findElement(By.id("ecg")).click();

        pause();

        Assert.assertTrue(
                driver.findElement(By.id("ecg")).isSelected());
    }


    // 5. DROPDOWN AND APPOINTMENT BOOKING
    @Test(priority = 5)
    public void appointmentBookingTest() {

        validLogin();

        driver.findElement(By.id("patientName"))
                .sendKeys("Rahul Sharma");

        pause();

        // DROPDOWN
        Select doctor = new Select(
                driver.findElement(By.id("doctor")));

        doctor.selectByVisibleText("Dr. Amit");

        pause();

        Select department = new Select(
                driver.findElement(By.id("department")));

        department.selectByVisibleText("Cardiology");

        pause();

        // DATE INPUT
        JavascriptExecutor js = (JavascriptExecutor) driver;

        js.executeScript(
                "document.getElementById('date').value='2027-01-15'");

        pause();

        // BUTTON CLICK
        driver.findElement(By.id("bookBtn")).click();

        pause();

        String result = driver.findElement(
                By.id("result")).getText();

        Assert.assertTrue(
                result.contains("Appointment booked successfully"));

        Assert.assertTrue(result.contains("Rahul Sharma"));

        pause();
    }


    // 6. NAVIGATION TEST - BACK, FORWARD, REFRESH
    @Test(priority = 6)
    public void navigationTest() {

        validLogin();

        // OPEN HELP PAGE
        driver.findElement(By.id("helpPageBtn")).click();

        pause();

        Assert.assertTrue(
                driver.getCurrentUrl().contains("#help"));

        // BACK
        driver.navigate().back();

        pause();

        Assert.assertTrue(
                driver.getCurrentUrl().contains("#home"));

        // FORWARD
        driver.navigate().forward();

        pause();

        Assert.assertTrue(
                driver.getCurrentUrl().contains("#help"));

        // REFRESH
        driver.navigate().refresh();

        pause();

        Assert.assertTrue(
                driver.getCurrentUrl().contains("#help"));
    }


    // 7. MANAGE WINDOW AND COOKIES
    @Test(priority = 7)
    public void manageTest() {

        // MAXIMIZE WINDOW
        driver.manage().window().maximize();

        pause();

        Assert.assertTrue(
                driver.manage().window().getSize().getWidth() > 0);

        // DELETE COOKIES
        driver.manage().deleteAllCookies();

        pause();

        Assert.assertTrue(
                driver.manage().getCookies().isEmpty());
    }


    // 8. WINDOW HANDLING TEST
    @Test(priority = 8)
    public void windowHandlingTest() {

        validLogin();

        String parentWindow = driver.getWindowHandle();

        // OPEN NEW WINDOW
        driver.findElement(By.id("openWindowBtn")).click();

        pause();

        wait.until(ExpectedConditions.numberOfWindowsToBe(2));

        Set<String> allWindows = driver.getWindowHandles();

        Assert.assertEquals(allWindows.size(), 2);

        // SWITCH TO CHILD WINDOW
        for (String window : allWindows) {

            if (!window.equals(parentWindow)) {

                driver.switchTo().window(window);

                break;
            }
        }

        pause();

        Assert.assertEquals(
                driver.getTitle(),
                "Hospital Help Window");

        String heading = driver.findElement(
                By.id("helpTitle")).getText();

        Assert.assertEquals(
                heading, "Hospital Help Window");

        pause();

        // CLOSE CHILD WINDOW
        driver.close();

        pause();

        // SWITCH BACK TO PARENT WINDOW
        driver.switchTo().window(parentWindow);

        Assert.assertTrue(
                driver.findElement(By.id("dashboard")).isDisplayed());

        pause();
    }


    // 9. LOGOUT TEST
    @Test(priority = 9)
    public void logoutTest() {

        validLogin();

        driver.findElement(By.id("logoutBtn")).click();

        pause();

        Assert.assertTrue(
                driver.findElement(By.id("login")).isDisplayed());

        Assert.assertTrue(
                driver.findElement(By.id("username")).isDisplayed());
    }


    // AFTER EACH TEST
    @AfterMethod
    public void tearDown() {

        if (driver != null) {

            pause();

            driver.quit();
        }
    }

}

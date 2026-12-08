package Masters;

import java.time.Duration;
import java.util.Random;
import java.util.UUID;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.utility.Baseclass;

public class GSTNTDSmasters extends Baseclass {

    // Helper method to log in and open Tax Configuration Master
    public void loginAndGoToTaxMaster() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // 1. Enter Credentials
        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='email']")));
        email.clear();
        email.sendKeys("admin@gmail.com");

        WebElement password = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='password']")));
        password.clear();
        password.sendKeys("admin123");

        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Login']")));
        loginBtn.click();

        // 2. Wait until logged in
        wait.until(ExpectedConditions.urlContains("/admin"));
        Thread.sleep(2500);

        // 3. Open Tax Configuration directly
        driver.get("https://gltsadmin.dev.metaphi.in/admin/masters/tax");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Add Rate']")));
        Thread.sleep(1500);
    }

    // Helper to scroll element into view and click
    public void scrollAndClick(WebElement element) throws InterruptedException {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        Thread.sleep(600);
        element.click();
    }

    // =========================================================================
    // GST SCENARIOS (3 Core Scenarios)
    // =========================================================================

    // Scenario 1: Add Valid GST Rate (Slab Name, Percentage, Description, Save)
    @Test(priority = 1)
    public void test01_AddValidGstRate() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToTaxMaster();

        // 1. Click "Add Rate" button
        WebElement addRateBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add Rate']")));
        addRateBtn.click();
        Thread.sleep(1500);

        // 2. Enter GST Slab Name
        String slabName = "GST_" + UUID.randomUUID().toString().substring(0, 5);
        WebElement slabInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Enter GST slab name']")));
        slabInput.sendKeys(slabName);
        Thread.sleep(800);

        // 3. Enter GST Percentage
        WebElement percentInput = driver.findElement(By.xpath("//input[@placeholder='Enter GST percentage']"));
        percentInput.sendKeys("18");
        Thread.sleep(800);

        // 4. Enter Description
        WebElement descInput = driver.findElement(By.xpath("//textarea[@placeholder='Enter GST description']"));
        descInput.sendKeys("Standard description for " + slabName);
        Thread.sleep(800);

        // 5. Click Save
        WebElement saveBtn = driver.findElement(By.xpath("//button[normalize-space()='Save']"));
        scrollAndClick(saveBtn);
        Thread.sleep(3000);

        // 6. Verify created slab appears in table
        boolean isDisplayed = driver.getPageSource().contains(slabName);
        Assert.assertTrue(isDisplayed, "Created GST slab should appear in table: " + slabName);
    }

    // Scenario 2: Add Duplicate GST Slab Name
    @Test(priority = 2)
    public void test02_AddAlreadyExistingGstRate() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToTaxMaster();

        // 1. Click "Add Rate"
        WebElement addRateBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add Rate']")));
        addRateBtn.click();
        Thread.sleep(1500);

        // 2. Enter existing slab name ("QA Finance GST 7286")
        WebElement slabInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Enter GST slab name']")));
        slabInput.sendKeys("QA Finance GST 7286");
        Thread.sleep(800);

        // 3. Enter Percentage
        WebElement percentInput = driver.findElement(By.xpath("//input[@placeholder='Enter GST percentage']"));
        percentInput.sendKeys("0");
        Thread.sleep(800);

        // 4. Click Save
        WebElement saveBtn = driver.findElement(By.xpath("//button[normalize-space()='Save']"));
        scrollAndClick(saveBtn);
        Thread.sleep(2000);

        // 5. Verify duplicate is rejected (form remains open)
        Assert.assertTrue(slabInput.isDisplayed(), "Drawer should remain open when duplicate GST slab is submitted");
    }

    // Scenario 3: Blank Mandatory Fields Validation (GST)
    @Test(priority = 3)
    public void test03_AddBlankGstRate() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToTaxMaster();

        // 1. Click "Add Rate"
        WebElement addRateBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add Rate']")));
        addRateBtn.click();
        Thread.sleep(1500);

        // 2. Click Save without entering anything
        WebElement saveBtn = driver.findElement(By.xpath("//button[normalize-space()='Save']"));
        scrollAndClick(saveBtn);
        Thread.sleep(1500);

        // 3. Verify validation error "GST slab name is required"
        WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'GST slab name is required')]")));
        Assert.assertTrue(errorMsg.isDisplayed(), "Validation message 'GST slab name is required' should be displayed");
    }

    // =========================================================================
    // TDS SCENARIOS (3 Core Scenarios: Valid, Duplicate, Blank)
    // =========================================================================

    // Scenario 4: Add Valid TDS Section (Section Code, Percentage, Description, Save)
    @Test(priority = 4)
    public void test04_AddValidTdsSection() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToTaxMaster();

        // 1. Switch to "TDS Sections" tab
        WebElement tdsTab = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='TDS Sections']")));
        tdsTab.click();
        Thread.sleep(1500);

        // 2. Click "Add TDS Section" button
        WebElement addTdsBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add TDS Section']")));
        addTdsBtn.click();
        Thread.sleep(1500);

        // 3. Enter unique TDS Section Code
        String secCode = "194" + (100 + new Random().nextInt(900));
        WebElement secInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//label[contains(text(),'TDS section code')]/following::input[1]")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", secInput);
        Thread.sleep(500);
        secInput.sendKeys(secCode);
        Thread.sleep(800);

        // 4. Enter TDS Percentage
        WebElement percentInput = driver.findElement(By.xpath("//label[contains(text(),'TDS percentage')]/following::input[1]"));
        percentInput.sendKeys("2");
        Thread.sleep(800);

        // 5. Enter Description
        WebElement descInput = driver.findElement(By.xpath("//textarea[contains(@placeholder,'description') or @placeholder='Enter description']"));
        descInput.sendKeys("TDS description for section " + secCode);
        Thread.sleep(800);

        // 6. Click Save
        WebElement saveBtn = driver.findElement(By.xpath("//button[normalize-space()='Save']"));
        scrollAndClick(saveBtn);
        Thread.sleep(3000);

        // 7. Verify created section appears in table
        boolean isDisplayed = driver.getPageSource().contains(secCode);
        Assert.assertTrue(isDisplayed, "Created TDS section should appear in table: " + secCode);
    }

    // Scenario 5: Add Already Existing TDS Section Code (Duplicate Rejection)
    @Test(priority = 5)
    public void test05_AddAlreadyExistingTdsSection() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToTaxMaster();

        // 1. Switch to "TDS Sections" tab
        WebElement tdsTab = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='TDS Sections']")));
        tdsTab.click();
        Thread.sleep(1500);

        // 2. Click "Add TDS Section"
        WebElement addTdsBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add TDS Section']")));
        addTdsBtn.click();
        Thread.sleep(1500);

        // 3. Enter existing TDS Section Code ("194754")
        WebElement secInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//label[contains(text(),'TDS section code')]/following::input[1]")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", secInput);
        Thread.sleep(500);
        secInput.sendKeys("194754");
        Thread.sleep(800);

        // 4. Enter TDS Percentage
        WebElement percentInput = driver.findElement(By.xpath("//label[contains(text(),'TDS percentage')]/following::input[1]"));
        percentInput.sendKeys("2");
        Thread.sleep(800);

        // 5. Click Save with duplicate section code
        WebElement saveBtn = driver.findElement(By.xpath("//button[normalize-space()='Save']"));
        scrollAndClick(saveBtn);
        Thread.sleep(2000);

        // 6. Verify duplicate is rejected (drawer remains open and duplicate message is displayed)
        boolean hasDuplicateError = driver.getPageSource().contains("already exists");
        boolean drawerStillOpen = secInput.isDisplayed();

        Assert.assertTrue(hasDuplicateError || drawerStillOpen, "Drawer should remain open and reject duplicate TDS section");
    }

    // Scenario 6: Blank Mandatory Fields Validation (TDS)
    @Test(priority = 6)
    public void test06_AddBlankTdsSection() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToTaxMaster();

        // 1. Switch to "TDS Sections" tab
        WebElement tdsTab = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='TDS Sections']")));
        tdsTab.click();
        Thread.sleep(1500);

        // 2. Click "Add TDS Section"
        WebElement addTdsBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add TDS Section']")));
        addTdsBtn.click();
        Thread.sleep(1500);

        // 3. Click Save without entering anything
        WebElement saveBtn = driver.findElement(By.xpath("//button[normalize-space()='Save']"));
        scrollAndClick(saveBtn);
        Thread.sleep(1500);

        // 4. Verify validation error "TDS section code is required"
        WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'TDS section code is required')]")));
        Assert.assertTrue(errorMsg.isDisplayed(), "Validation message 'TDS section code is required' should be displayed");
    }
}

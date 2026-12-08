package Masters;

import java.time.Duration;
import java.util.List;
import java.util.Random;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.utility.Baseclass;

public class SACcodeMasters extends Baseclass {

    // Helper method to log in and open SAC Code Master
    public void loginAndGoToSacCodeMaster() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // 1. Enter Credentials
        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='email']")));
        email.clear();
        email.sendKeys("admin@gmail.com");

        WebElement password = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='password']")));
        password.clear();
        password.sendKeys("admin@123");

        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Login']")));
        loginBtn.click();

        // 2. Wait until logged in
        wait.until(ExpectedConditions.urlContains("/admin"));
        Thread.sleep(2500);

        // 3. Open SAC Code Master directly
        driver.get("https://gltsadmin.dev.metaphi.in/admin/masters/sac-codes");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Add SAC Code']")));
        Thread.sleep(1500);
    }

    // Helper to scroll element into view and click
    public void scrollAndClick(WebElement element) throws InterruptedException {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        Thread.sleep(600);
        element.click();
    }

    // Scenario 1: Add Valid SAC Code
    // (SAC Code, SAC Title, Description, Category, Default GST Rate, Applicable For, Save)
    @Test(priority = 1)
    public void test01_AddValidSacCode() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToSacCodeMaster();

        // 1. Click "Add SAC Code" button
        WebElement addSacBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add SAC Code']")));
        addSacBtn.click();
        Thread.sleep(1500);

        // 2. Enter unique 6-digit SAC Code
        String sacCode = "99" + (1000 + new Random().nextInt(9000));
        WebElement sacCodeInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Enter SAC code']")));
        sacCodeInput.sendKeys(sacCode);
        Thread.sleep(800);

        // 3. Enter SAC Title
        WebElement titleInput = driver.findElement(By.xpath("//input[@placeholder='Enter SAC title']"));
        titleInput.sendKeys("Auto SAC " + sacCode);
        Thread.sleep(800);

        // 4. Enter Description
        WebElement descInput = driver.findElement(By.xpath("//textarea[@placeholder='Enter SAC description']"));
        descInput.sendKeys("Standard service description for SAC " + sacCode);
        Thread.sleep(800);

        // 5. Select Category
        WebElement catDropdown = driver.findElement(
                By.xpath("//label[contains(text(),'Category')]/following::div[@role='combobox'][1]"));
        scrollAndClick(catDropdown);
        Thread.sleep(1000);
        List<WebElement> catOptions = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//li[@role='option']")));
        if (!catOptions.isEmpty()) {
            catOptions.get(0).click();
        }
        Thread.sleep(1000);

        // 6. Select Default GST Rate
        WebElement gstDropdown = driver.findElement(
                By.xpath("//label[contains(text(),'Default GST rate')]/following::div[@role='combobox'][1]"));
        scrollAndClick(gstDropdown);
        Thread.sleep(1000);
        List<WebElement> gstOptions = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//li[@role='option']")));
        if (!gstOptions.isEmpty()) {
            gstOptions.get(0).click();
        }
        Thread.sleep(1000);

        // 7. Select Applicable For
        WebElement appInput = driver.findElement(By.xpath("//input[@placeholder='Select applicability']"));
        scrollAndClick(appInput);
        Thread.sleep(1000);
        WebElement opt = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//li[@role='option'][1]")));
        opt.click();
        Thread.sleep(800);
        appInput.sendKeys(Keys.ESCAPE);
        Thread.sleep(800);

        // 8. Click Save
        WebElement saveBtn = driver.findElement(By.xpath("//div[contains(@class,'MuiDrawer')]//button[normalize-space()='Save']"));
        scrollAndClick(saveBtn);
        Thread.sleep(3000);

        // 9. Verify created SAC Code appears in table
        boolean isDisplayed = driver.getPageSource().contains(sacCode);
        Assert.assertTrue(isDisplayed, "Created SAC Code should appear in table: " + sacCode);
    }

    // Scenario 2: Add Duplicate SAC Code
    @Test(priority = 2)
    public void test02_AddAlreadyExistingSacCode() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToSacCodeMaster();

        // 1. Click "Add SAC Code"
        WebElement addSacBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add SAC Code']")));
        addSacBtn.click();
        Thread.sleep(1500);

        // 2. Enter already existing SAC Code ("998596")
        WebElement sacCodeInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Enter SAC code']")));
        sacCodeInput.sendKeys("998596");
        Thread.sleep(800);

        // 3. Enter Title
        WebElement titleInput = driver.findElement(By.xpath("//input[@placeholder='Enter SAC title']"));
        titleInput.sendKeys("Duplicate Test Title");

        // 4. Select Category
        WebElement catDropdown = driver.findElement(
                By.xpath("//label[contains(text(),'Category')]/following::div[@role='combobox'][1]"));
        scrollAndClick(catDropdown);
        Thread.sleep(1000);
        List<WebElement> catOptions = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//li[@role='option']")));
        if (!catOptions.isEmpty()) {
            catOptions.get(0).click();
        }
        Thread.sleep(1000);

        // 5. Select Default GST Rate
        WebElement gstDropdown = driver.findElement(
                By.xpath("//label[contains(text(),'Default GST rate')]/following::div[@role='combobox'][1]"));
        scrollAndClick(gstDropdown);
        Thread.sleep(1000);
        List<WebElement> gstOptions = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//li[@role='option']")));
        if (!gstOptions.isEmpty()) {
            gstOptions.get(0).click();
        }
        Thread.sleep(1000);

        // 6. Select Applicable For
        WebElement appInput = driver.findElement(By.xpath("//input[@placeholder='Select applicability']"));
        scrollAndClick(appInput);
        Thread.sleep(1000);
        WebElement opt = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//li[@role='option'][1]")));
        opt.click();
        Thread.sleep(800);
        appInput.sendKeys(Keys.ESCAPE);
        Thread.sleep(800);

        // 7. Click Save
        WebElement saveBtn = driver.findElement(By.xpath("//div[contains(@class,'MuiDrawer')]//button[normalize-space()='Save']"));
        scrollAndClick(saveBtn);
        Thread.sleep(2000);

        // 8. Verify duplicate submission is rejected (drawer remains open)
        Assert.assertTrue(sacCodeInput.isDisplayed(), "Drawer should remain open when duplicate SAC Code is submitted");
    }

    // Scenario 3: Blank Mandatory Fields Validation
    @Test(priority = 3)
    public void test03_AddBlankSacCode() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToSacCodeMaster();

        // 1. Click "Add SAC Code"
        WebElement addSacBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add SAC Code']")));
        addSacBtn.click();
        Thread.sleep(1500);

        // 2. Click Save immediately without entering anything
        WebElement saveBtn = driver.findElement(By.xpath("//div[contains(@class,'MuiDrawer')]//button[normalize-space()='Save']"));
        scrollAndClick(saveBtn);
        Thread.sleep(1500);

        // 3. Verify validation error "SAC code is required"
        WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'SAC code is required')]")));
        Assert.assertTrue(errorMsg.isDisplayed(), "Validation message 'SAC code is required' should be displayed");
    }
}
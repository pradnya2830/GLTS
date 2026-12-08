package Masters;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.utility.Baseclass;

public class Organization_location_msters extends Baseclass {

    // Helper method to log in and open Organization & Location Master
    public void loginAndGoToOrgLocation() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // 1. Enter Login Credentials
        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='email']")));
        email.clear();
        email.sendKeys("admin@gmail.com");

        WebElement password = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='password']")));
        password.clear();
        password.sendKeys("admin123");

        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Login']")));
        loginBtn.click();

        Thread.sleep(2000);

        // 2. Navigate directly to Organization & Location Master
        driver.get("https://gltsadmin.dev.metaphi.in/admin/masters/organization-location");
        Thread.sleep(2500);
    }

    // Helper to scroll element into view before clicking
    public void scrollAndClick(WebElement element) throws InterruptedException {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        Thread.sleep(800);
        element.click();
    }

    // Scenario 1: Add Valid Organization & Location
    @Test(priority = 1)
    public void test01_AddValidOrganizationLocation() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        loginAndGoToOrgLocation();

        // 1. Click "Add location"
        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add location']")));
        addBtn.click();
        Thread.sleep(1500);

        // 2. Enter unique Name
        String locName = "Branch_" + UUID.randomUUID().toString().substring(0, 5);
        WebElement nameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@placeholder='e.g. GLTS Mumbai']")));
        nameInput.sendKeys(locName);

        // 3. Enter Contact Person
        WebElement contactInput = driver.findElement(By.xpath("//input[@placeholder='Contact person name']"));
        contactInput.sendKeys("John Doe");

        // 4. Enter Mobile Number
        WebElement mobileInput = driver.findElement(By.xpath("//input[contains(@placeholder,'+91')]"));
        mobileInput.sendKeys("9876543210");

        // 5. Enter Email
        WebElement emailInput = driver.findElement(By.xpath("//input[@placeholder='email@company.com']"));
        emailInput.sendKeys("branch_" + UUID.randomUUID().toString().substring(0, 4) + "@test.com");

        // 6. Enter Street Address
        WebElement addressInput = driver.findElement(By.xpath("//textarea[@placeholder='Street address']"));
        addressInput.sendKeys("123 Business Park, Main Street");

        // 7. Select Country
        WebElement countryDropdown = driver.findElement(By.xpath("//label[contains(text(),'Country')]/following::div[@role='combobox'][1]"));
        scrollAndClick(countryDropdown);
        Thread.sleep(1000);
        List<WebElement> countryOptions = driver.findElements(By.xpath("//li[@role='option']"));
        if (!countryOptions.isEmpty()) {
            countryOptions.get(0).click();
        }
        Thread.sleep(1500);

        // 8. Select State
        WebElement stateDropdown = driver.findElement(By.xpath("//label[contains(text(),'State')]/following::div[@role='combobox'][1]"));
        scrollAndClick(stateDropdown);
        Thread.sleep(1000);
        List<WebElement> stateOptions = driver.findElements(By.xpath("//li[@role='option']"));
        if (!stateOptions.isEmpty()) {
            stateOptions.get(0).click();
        }
        Thread.sleep(1500);

        // 9. Select City
        WebElement cityDropdown = driver.findElement(By.xpath("//label[contains(text(),'City')]/following::div[@role='combobox'][1]"));
        scrollAndClick(cityDropdown);
        Thread.sleep(1000);
        List<WebElement> cityOptions = driver.findElements(By.xpath("//li[@role='option']"));
        if (!cityOptions.isEmpty()) {
            cityOptions.get(0).click();
        }
        Thread.sleep(1000);

        // 10. Enter Pincode
        WebElement pincodeInput = driver.findElement(By.xpath("//input[@placeholder='Enter pincode']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", pincodeInput);
        Thread.sleep(500);
        pincodeInput.sendKeys("400001");
        Thread.sleep(1000);

        // 11. Click Save
        WebElement saveBtn = driver.findElement(By.xpath("//div[contains(@class,'MuiDrawer')]//button[normalize-space()='Save']"));
        scrollAndClick(saveBtn);
        Thread.sleep(3000);

        // 12. Verify row created in table
        boolean isDisplayed = driver.getPageSource().contains(locName);
        Assert.assertTrue(isDisplayed, "Created organization/location should appear in the table: " + locName);
    }

    // Scenario 2: Add Already Existing Organization / Location
    @Test(priority = 2)
    public void test02_AddAlreadyExistingOrganizationLocation() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        loginAndGoToOrgLocation();

        // 1. Click "Add location"
        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add location']")));
        addBtn.click();
        Thread.sleep(1500);

        // 2. Enter already existing location name
        WebElement nameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@placeholder='e.g. GLTS Mumbai']")));
        nameInput.sendKeys("Test Org Auto 01");

        // 3. Fill required fields
        driver.findElement(By.xpath("//input[@placeholder='Contact person name']")).sendKeys("Duplicate Contact");
        driver.findElement(By.xpath("//input[contains(@placeholder,'+91')]")).sendKeys("9876543210");
        driver.findElement(By.xpath("//input[@placeholder='email@company.com']")).sendKeys("duplicate@test.com");
        driver.findElement(By.xpath("//textarea[@placeholder='Street address']")).sendKeys("456 Duplicate St");

        // Country
        WebElement countryDropdown = driver.findElement(By.xpath("//label[contains(text(),'Country')]/following::div[@role='combobox'][1]"));
        scrollAndClick(countryDropdown);
        Thread.sleep(1000);
        List<WebElement> countryOptions = driver.findElements(By.xpath("//li[@role='option']"));
        if (!countryOptions.isEmpty()) {
            countryOptions.get(0).click();
        }
        Thread.sleep(1500);

        // State
        WebElement stateDropdown = driver.findElement(By.xpath("//label[contains(text(),'State')]/following::div[@role='combobox'][1]"));
        scrollAndClick(stateDropdown);
        Thread.sleep(1000);
        List<WebElement> stateOptions = driver.findElements(By.xpath("//li[@role='option']"));
        if (!stateOptions.isEmpty()) {
            stateOptions.get(0).click();
        }
        Thread.sleep(1500);

        // City
        WebElement cityDropdown = driver.findElement(By.xpath("//label[contains(text(),'City')]/following::div[@role='combobox'][1]"));
        scrollAndClick(cityDropdown);
        Thread.sleep(1000);
        List<WebElement> cityOptions = driver.findElements(By.xpath("//li[@role='option']"));
        if (!cityOptions.isEmpty()) {
            cityOptions.get(0).click();
        }
        Thread.sleep(1000);

        // Pincode
        WebElement pincodeInput = driver.findElement(By.xpath("//input[@placeholder='Enter pincode']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", pincodeInput);
        pincodeInput.sendKeys("400001");
        Thread.sleep(1000);

        // Click Save
        WebElement saveBtn = driver.findElement(By.xpath("//div[contains(@class,'MuiDrawer')]//button[normalize-space()='Save']"));
        scrollAndClick(saveBtn);
        Thread.sleep(2000);

        // Verify rejection: duplicate alert message or drawer remains open
        boolean duplicateAlertShown = driver.getPageSource().contains("already exists");
        boolean drawerStillOpen = nameInput.isDisplayed();

        Assert.assertTrue(duplicateAlertShown || drawerStillOpen, "Duplicate organization should be rejected");
    }

    // Scenario 3: Blank Mandatory Fields Validation
    @Test(priority = 3)
    public void test03_AddBlankOrganizationLocation() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        loginAndGoToOrgLocation();

        // 1. Click "Add location"
        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add location']")));
        addBtn.click();
        Thread.sleep(1500);

        // 2. Click Save without entering anything
        WebElement saveBtn = driver.findElement(By.xpath("//div[contains(@class,'MuiDrawer')]//button[normalize-space()='Save']"));
        scrollAndClick(saveBtn);
        Thread.sleep(1500);

        // 3. Verify validation error "Name is required"
        WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(text(),'Name is required')]")));
        Assert.assertTrue(errorMsg.isDisplayed(), "Validation message 'Name is required' should be displayed");
    }
}

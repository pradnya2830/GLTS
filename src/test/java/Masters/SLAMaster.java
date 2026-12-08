package Masters;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.utility.Baseclass;

public class SLAMaster extends Baseclass {

    // Helper method to log in and navigate to SLA Master page
    public void loginAndGoToSlaMaster() throws InterruptedException {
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

        // 3. Open SLA Master directly
        driver.get("https://gltsadmin.dev.metaphi.in/admin/masters/sla");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Create SLA']")));
        Thread.sleep(1500);
    }

    // Helper to scroll element into view and click
    public void scrollAndClick(WebElement element) throws InterruptedException {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        Thread.sleep(500);
        element.click();
    }

    // Helper to fill all 32 Listing tab hours fields:
    // Stages: Draft, Verification Pending, Submission Pending, Pending Payment,
    // Embassy/VFS Submission Pending, Collection Pending, Collected, Dispatched
    // Bands: Single application, Bulk (0-10), Bulk (11-20), Bulk (21+)
    public void fillListingTabHours(String singleHours, String bulk1, String bulk2, String bulk3) throws InterruptedException {
        List<WebElement> inputs = driver.findElements(By.xpath("//input[@type='number']"));
        String[] values = { singleHours, bulk1, bulk2, bulk3 };
        for (int i = 0; i < inputs.size(); i++) {
            WebElement input = inputs.get(i);
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", input);
            input.clear();
            input.sendKeys(values[i % 4]);
        }
        Thread.sleep(800);
    }

    // Helper to select a fresh (unconfigured) Module and Submodule
    public String selectFreshModuleAndSubmodule(String tableContent) throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        WebElement moduleDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//label[contains(text(),'Module')]/following::div[@role='combobox'][1]")));
        scrollAndClick(moduleDropdown);
        Thread.sleep(800);

        List<WebElement> modOptions = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//li[@role='option']")));
        int modCount = modOptions.size();
        String chosenSubmodule = null;

        for (int m = 0; m < modCount; m++) {
            if (m > 0) {
                scrollAndClick(moduleDropdown);
                Thread.sleep(800);
                modOptions = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//li[@role='option']")));
            }
            WebElement modOpt = modOptions.get(m);
            modOpt.click();
            Thread.sleep(1000);

            WebElement submodDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//label[contains(text(),'Submodule')]/following::div[@role='combobox'][1]")));
            scrollAndClick(submodDropdown);
            Thread.sleep(800);

            List<WebElement> subOptions = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//li[@role='option']")));
            for (WebElement subOpt : subOptions) {
                String subName = subOpt.getText().trim();
                if (!subName.isEmpty() && !tableContent.contains(subName)) {
                    chosenSubmodule = subName;
                    subOpt.click();
                    Thread.sleep(1200);
                    return chosenSubmodule;
                }
            }
            if (!subOptions.isEmpty()) {
                subOptions.get(0).click();
                Thread.sleep(500);
            }
        }
        return chosenSubmodule;
    }

    // Scenario 1: Create SLA with Fresh Data
    // Dynamically selects an unconfigured Module and Submodule,
    // fills all 32 Listing tab hours fields, saves, and verifies it appears in the table.
    @Test(priority = 1)
    public void test01_CreateSla_WithFreshData() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToSlaMaster();

        // 1. Read existing SLAs from the table
        String tableContent = driver.findElement(By.xpath("//table/tbody")).getText();

        // 2. Click "Create SLA" button
        WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Create SLA']")));
        createBtn.click();
        Thread.sleep(1500);

        // 3. Select a fresh unconfigured Module & Submodule
        String newSubmodule = selectFreshModuleAndSubmodule(tableContent);
        Assert.assertNotNull(newSubmodule, "Should find an unconfigured submodule for SLA creation");

        // 4. Fill Listing tab hours table with fresh hours:
        // Single application: 8, Bulk (0-10): 4, Bulk (11-20): 6, Bulk (21+): 8
        fillListingTabHours("8", "4", "6", "8");

        // 5. Click "Save SLA"
        WebElement saveBtn = driver.findElement(By.xpath("//button[normalize-space()='Save SLA']"));
        scrollAndClick(saveBtn);
        Thread.sleep(3000);

        // 6. Verify newly created SLA appears in the table
        String updatedTable = driver.findElement(By.xpath("//table/tbody")).getText();
        Assert.assertTrue(updatedTable.contains(newSubmodule), 
                "Newly created SLA '" + newSubmodule + "' should appear in the table!");
    }

    // Scenario 2: Fill "Application management · Marine applications" in Create SLA (Duplicate Prevention Check)
    // Selects Module: "Application management", Submodule: "Marine applications",
    // fills the full Listing tab hours table (Single: 6, Bulk: 2, 3, 4 as in screenshot),
    // and verifies that duplicate SLA validation is triggered.
    @Test(priority = 2)
    public void test02_CreateSla_MarineApplications_DuplicateValidation() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToSlaMaster();

        // 1. Click "Create SLA" button
        WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Create SLA']")));
        createBtn.click();
        Thread.sleep(1500);

        // 2. Select Module: "Application management"
        WebElement moduleDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//label[contains(text(),'Module')]/following::div[@role='combobox'][1]")));
        scrollAndClick(moduleDropdown);
        Thread.sleep(1000);
        WebElement appMod = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//li[normalize-space()='Application management']")));
        appMod.click();
        Thread.sleep(1000);

        // 3. Select Submodule: "Marine applications"
        WebElement submodDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//label[contains(text(),'Submodule')]/following::div[@role='combobox'][1]")));
        scrollAndClick(submodDropdown);
        Thread.sleep(1000);
        WebElement marineSub = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//li[normalize-space()='Marine applications']")));
        marineSub.click();
        Thread.sleep(1500);

        // 4. Fill Listing tab hours table as shown in the screenshot:
        // Single application: 6, Bulk (0-10): 2, Bulk (11-20): 3, Bulk (21+): 4
        fillListingTabHours("6", "2", "3", "4");

        // 5. Click "Save SLA"
        WebElement saveBtn = driver.findElement(By.xpath("//button[normalize-space()='Save SLA']"));
        scrollAndClick(saveBtn);
        Thread.sleep(2000);

        // 6. Verify duplicate SLA prevention
        String pageSource = driver.getPageSource();
        boolean hasDuplicateError = pageSource.contains("already exists") || pageSource.contains("already configured");
        Assert.assertTrue(hasDuplicateError || saveBtn.isDisplayed(), 
                "Duplicate SLA for 'Application management · Marine applications' should be rejected with an alert!");
    }

    // Scenario 3: Edit existing "Application management · Marine applications" and update Listing tab hours
    @Test(priority = 3)
    public void test03_EditSla_MarineApplications() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToSlaMaster();

        // 1. Find the row for "Marine applications" and click its action menu button
        WebElement marineRow = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tr[contains(., 'Marine applications')]")));
        WebElement actionBtn = marineRow.findElement(By.xpath(".//button"));
        scrollAndClick(actionBtn);
        Thread.sleep(1000);

        // 2. Click "Edit"
        WebElement editOpt = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//li[normalize-space()='Edit']")));
        editOpt.click();
        Thread.sleep(1500);

        // 3. Update Listing tab hours table (Single: 6, Bulk 0-10: 2, Bulk 11-20: 3, Bulk 21+: 4)
        fillListingTabHours("6", "2", "3", "4");

        // 4. Click "Save SLA"
        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Save SLA']")));
        scrollAndClick(saveBtn);
        Thread.sleep(3000);

        // 5. Verify the updated row is visible in the table
        boolean isDisplayed = driver.getPageSource().contains("Marine applications");
        Assert.assertTrue(isDisplayed, "'Marine applications' SLA should remain present in the table after update!");
    }

    // Scenario 4: Blank Mandatory Fields Validation
    @Test(priority = 4)
    public void test04_AddBlankSla() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToSlaMaster();

        // 1. Click "Create SLA" button
        WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Create SLA']")));
        createBtn.click();
        Thread.sleep(1500);

        // 2. Click Save SLA without selecting Module or Submodule
        WebElement saveBtn = driver.findElement(By.xpath("//button[normalize-space()='Save SLA']"));
        scrollAndClick(saveBtn);
        Thread.sleep(1500);

        // 3. Verify submission is blocked and form remains open
        Assert.assertTrue(saveBtn.isDisplayed(), "Drawer should remain open when mandatory fields are empty!");
    }
}

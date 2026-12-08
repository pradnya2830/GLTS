package Masters;

import java.time.Duration;
import java.util.UUID;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.utility.Baseclass;

public class workflowMaster extends Baseclass {

    // Helper method to log in and open Workflow Master
    public void loginAndGoToWorkflowMaster() throws InterruptedException {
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

        // 3. Open Workflow Master directly
        driver.get("https://gltsadmin.dev.metaphi.in/admin/masters/workflows");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Create Workflow']")));
        Thread.sleep(1500);
    }

    // Helper to scroll element into view and click
    public void scrollAndClick(WebElement element) throws InterruptedException {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        Thread.sleep(600);
        element.click();
    }

    // Scenario 1: Add Valid Workflow
    // (Workflow Name, Description, Status Step, Save Workflow)
    @Test(priority = 1)
    public void test01_AddValidWorkflow() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToWorkflowMaster();

        // 1. Click "Create Workflow" button
        WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Create Workflow']")));
        createBtn.click();
        Thread.sleep(1500);

        // 2. Enter unique Workflow Name
        String wfName = "WF_" + UUID.randomUUID().toString().substring(0, 5);
        WebElement nameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='e.g. Standard Visa Processing']")));
        nameInput.sendKeys(wfName);
        Thread.sleep(800);

        // 3. Enter Description
        WebElement descInput = driver.findElement(By.xpath("//textarea[@placeholder='Brief description of this workflow']"));
        descInput.sendKeys("Automated workflow description for " + wfName);
        Thread.sleep(800);

        // 4. Enter Status step and Remarks
        WebElement statusInput = driver.findElement(By.xpath("//input[@placeholder='e.g. Under Review']"));
        statusInput.sendKeys("Under Review");
        Thread.sleep(800);

        try {
            WebElement remarksInput = driver.findElement(By.xpath("//textarea[@placeholder='Optional notes for this status step']"));
            remarksInput.sendKeys("Document review and initial verification step");
            Thread.sleep(600);
        } catch (Exception ignored) {}

        // 5. Commit status step into sequence by clicking "+ Add Status"
        WebElement addStatusBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(.,'Add Status')]")));
        scrollAndClick(addStatusBtn);
        Thread.sleep(1200);

        // 6. Click Save Workflow button
        WebElement saveBtn = driver.findElement(By.xpath("//button[normalize-space()='Save Workflow']"));
        scrollAndClick(saveBtn);
        Thread.sleep(3000);

        // 7. Verify created workflow appears in the table
        boolean isDisplayed = driver.getPageSource().contains(wfName);
        Assert.assertTrue(isDisplayed, "Created workflow should appear in the table: " + wfName);
    }

    // Scenario 2: Add Duplicate Workflow Name
    @Test(priority = 2)
    public void test02_AddAlreadyExistingWorkflow() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToWorkflowMaster();

        // 1. Click "Create Workflow"
        WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Create Workflow']")));
        createBtn.click();
        Thread.sleep(1500);

        // 2. Enter already existing workflow name ("QA_MO_WF_1021_A")
        WebElement nameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='e.g. Standard Visa Processing']")));
        nameInput.sendKeys("QA_MO_WF_1021_A");
        Thread.sleep(800);

        // 3. Enter Status step and click Add Status
        WebElement statusInput = driver.findElement(By.xpath("//input[@placeholder='e.g. Under Review']"));
        statusInput.sendKeys("Under Review");
        Thread.sleep(800);

        WebElement addStatusBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(.,'Add Status')]")));
        scrollAndClick(addStatusBtn);
        Thread.sleep(1000);

        // 4. Click Save Workflow
        WebElement saveBtn = driver.findElement(By.xpath("//button[normalize-space()='Save Workflow']"));
        scrollAndClick(saveBtn);
        Thread.sleep(2000);

        // 5. Verify duplicate is rejected (drawer remains open or error shown)
        boolean isDrawerOpen = !driver.findElements(By.xpath("//input[@placeholder='e.g. Standard Visa Processing']")).isEmpty();
        Assert.assertTrue(isDrawerOpen, "Drawer should remain open when duplicate workflow is submitted");
    }

    // Scenario 3: Blank Mandatory Fields Validation
    @Test(priority = 3)
    public void test03_AddBlankWorkflow() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        loginAndGoToWorkflowMaster();

        // 1. Click "Create Workflow"
        WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Create Workflow']")));
        createBtn.click();
        Thread.sleep(1500);

        // 2. Click Save Workflow immediately without entering name
        WebElement saveBtn = driver.findElement(By.xpath("//button[normalize-space()='Save Workflow']"));
        scrollAndClick(saveBtn);
        Thread.sleep(1500);

        // 3. Verify validation error "Workflow name is required"
        WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'Workflow name is required')]")));
        Assert.assertTrue(errorMsg.isDisplayed(), "Validation message 'Workflow name is required' should be displayed");
    }
}


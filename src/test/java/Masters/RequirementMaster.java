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

public class RequirementMaster extends Baseclass {

    // Helper method to log in and open the Requirement Create page directly
    public void loginAndGoToCreateRequirement() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));

        // 1. Enter Credentials
        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='email']")));
        email.clear();
        email.sendKeys("admin@gmail.com");

        WebElement password = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='password']")));
        password.clear();
        password.sendKeys("admin@123");

        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Login']")));
        loginBtn.click();

        Thread.sleep(2000);

        // 2. Open Create Requirement page directly
        driver.get("https://gltsadmin.dev.metaphi.in/admin/masters/requirements/new");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[contains(@placeholder,'Schengen') or @placeholder='e.g. Schengen tourist intake']")));
        Thread.sleep(1000);
    }

    // Scenario 1: Add Valid Requirement Pack (Automates Name, Description, Question, Option 1, Option 2, Submit)
    @Test(priority = 1)
    public void test01_AddValidRequirementPack() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        loginAndGoToCreateRequirement();

        // 1. Enter Pack Name
        String packName = "ReqPack_" + UUID.randomUUID().toString().substring(0, 5);
        WebElement nameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[contains(@placeholder,'Schengen') or @placeholder='e.g. Schengen tourist intake']")));
        nameInput.sendKeys(packName);
        Thread.sleep(800);

        // 2. Enter Description
        WebElement descInput = driver.findElement(
                By.xpath("//input[contains(@placeholder,'Optional summary') or @placeholder='Optional summary for ops']"));
        descInput.sendKeys("Operational requirements summary for " + packName);
        Thread.sleep(800);

        // 3. Click "Add question" button
        WebElement addQuestionBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add question']")));
        addQuestionBtn.click();
        Thread.sleep(1000);

        // 4. Enter Question
        WebElement questionInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@placeholder='Enter your question']")));
        questionInput.sendKeys("Do you have an existing tourist visa?");
        Thread.sleep(800);

        // 5. Enter Option 1
        WebElement opt1 = driver.findElement(By.xpath("//input[@placeholder='Option 1']"));
        opt1.sendKeys("Yes");
        Thread.sleep(800);

        // 6. Enter Option 2
        WebElement opt2 = driver.findElement(By.xpath("//input[@placeholder='Option 2']"));
        opt2.sendKeys("No");
        Thread.sleep(800);

        // 7. Click Submit button
        WebElement submitBtn = driver.findElement(By.xpath("//button[normalize-space()='Submit']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", submitBtn);
        Thread.sleep(500);
        submitBtn.click();
        Thread.sleep(3000);

        // 8. Verify created pack appears on the listing page
        boolean isDisplayed = driver.getPageSource().contains(packName);
        Assert.assertTrue(isDisplayed, "Created requirement pack should appear on the listing page: " + packName);
    }

    // Scenario 2: Add Duplicate Requirement Pack Name
    @Test(priority = 2)
    public void test02_AddAlreadyExistingRequirementPack() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        loginAndGoToCreateRequirement();

        // 1. Enter existing name (BACKGROUND CHECK)
        WebElement nameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[contains(@placeholder,'Schengen') or @placeholder='e.g. Schengen tourist intake']")));
        nameInput.sendKeys("BACKGROUND CHECK");
        Thread.sleep(800);

        // 2. Add question and options
        WebElement addQuestionBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add question']")));
        addQuestionBtn.click();
        Thread.sleep(1000);

        WebElement questionInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@placeholder='Enter your question']")));
        questionInput.sendKeys("Verify police record?");

        driver.findElement(By.xpath("//input[@placeholder='Option 1']")).sendKeys("Yes");
        driver.findElement(By.xpath("//input[@placeholder='Option 2']")).sendKeys("No");
        Thread.sleep(800);

        // 3. Submit duplicate
        WebElement submitBtn = driver.findElement(By.xpath("//button[normalize-space()='Submit']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", submitBtn);
        Thread.sleep(500);
        submitBtn.click();
        Thread.sleep(2500);

        // 4. Verify page remains on create form (duplicate prevented)
        boolean stillOnForm = driver.getCurrentUrl().contains("/requirements/new");
        Assert.assertTrue(stillOnForm, "Should remain on create page when duplicate pack is submitted");
    }

    // Scenario 3: Blank Mandatory Fields Validation
    @Test(priority = 3)
    public void test03_AddBlankRequirementPack() throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        loginAndGoToCreateRequirement();

        // 1. Click Submit immediately without entering any fields
        WebElement submitBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Submit']")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", submitBtn);
        Thread.sleep(500);
        submitBtn.click();
        Thread.sleep(1500);

        // 2. Verify submission is blocked and user remains on create page
        Assert.assertTrue(driver.getCurrentUrl().contains("/requirements/new"), "Submission must be blocked when mandatory fields are blank");
    }
}

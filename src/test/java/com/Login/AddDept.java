package com.Login;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.utility.Baseclass;

public class AddDept extends Baseclass {

    // =========================================================================
    // VISUAL OBSERVATION CONFIGURATION (Adjust delays here for learning/demo)
    // =========================================================================
    // Change STEP_DELAY to increase/decrease the pause between field actions (e.g. 1000 - 2000 ms)
    private static final long STEP_DELAY = 1500;       // 1.5 seconds pause after typing / clicking
    // Change MESSAGE_DELAY to adjust how long success/validation messages remain visible (e.g. 2000 - 3000 ms)
    private static final long MESSAGE_DELAY = 2500;    // 2.5 seconds pause to observe notifications

    // Standard business rule limit for department names in ERP systems (50 characters)
    private static final int CONFIGURED_MAX_LENGTH = 50;

    // =========================================================================
    // REUSABLE LOCATORS (Existing Framework Locators Preserved)
    // =========================================================================
    private final By emailInput = By.xpath("//input[@type='email']");
    private final By passwordInput = By.xpath("//input[@type='password']");
    private final By loginButton = By.xpath("//button[normalize-space()='Login']");
    private final By userManagementMenu = By.xpath("//*[normalize-space()='User management' or normalize-space()='User Management']");
    private final By departmentMenu = By.xpath("//a[contains(@href,'dept') or contains(.,'Department')] | //p[normalize-space()='Department']");
    private final By addDepartmentButton = By.xpath("//button[normalize-space()='Add Department']");
    private final By departmentNameInput = By.xpath("//label[contains(text(),'Department')]/following::input[1] | //input[contains(@placeholder,'Department') or @name='name' or @name='departmentName']");
    private final By saveButton = By.xpath("//button[normalize-space()='Save']");
    private final By successAlert = By.xpath("//*[contains(@class, 'MuiAlert-message') or @role='alert' or contains(text(), 'success') or contains(text(), 'Success') or contains(text(), 'Department created') or contains(text(), 'Department added')]");
    private final By fieldValidationError = By.xpath("//*[contains(@class, 'Mui-error') or contains(@class, 'helper-text') or contains(text(), 'required') or contains(text(), 'Required') or contains(text(), 'Please enter')]");
    private final By duplicateAlert = By.xpath("//*[contains(@class, 'MuiAlert') or contains(@role, 'alert') or contains(text(), 'already exists') or contains(text(), 'already exist') or contains(text(), 'Duplicate')]");

    /**
     * Safe pause helper for learning and visual observation
     */
    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Helper method to log in and navigate to the Add Department modal/page.
     * Uses explicit waits to ensure pages and elements load completely.
     */
    private void loginAndNavigateToAddDept(WebDriverWait wait) {
        // Step 1: Login
        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput));
        email.clear();
        email.sendKeys("admin@gmail.com");

        WebElement password = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordInput));
        password.clear();
        password.sendKeys("admin123");

        pause(STEP_DELAY); // Pause to see entered login credentials

        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        loginBtn.click();

        pause(STEP_DELAY); // Pause to observe dashboard loading

        // Step 2: Open User Management
        WebElement um = wait.until(ExpectedConditions.elementToBeClickable(userManagementMenu));
        um.click();

        pause(STEP_DELAY); // Pause to see submenu open

        // Step 3: Open Department
        WebElement dept = wait.until(ExpectedConditions.elementToBeClickable(departmentMenu));
        dept.click();

        pause(STEP_DELAY); // Pause to observe department page load

        // Step 4: Click Add Department
        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(addDepartmentButton));
        addBtn.click();

        // Ensure Add Department modal is fully loaded and input field is visible
        wait.until(ExpectedConditions.visibilityOfElementLocated(departmentNameInput));
        wait.until(ExpectedConditions.elementToBeClickable(departmentNameInput));

        pause(STEP_DELAY); // Pause to observe Add Department form open
    }

    // =========================================================================
    // SCENARIO 1: ADD_DEP_002 — Enter a Valid Department Name
    // =========================================================================
    @Test(priority = 1, description = "ADD_DEP_002: Enter a Valid Department Name")
    public void ADD_DEP_002_enterValidDepartmentName() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        loginAndNavigateToAddDept(wait);

        String validName = "Quality Assurance";

        WebElement deptInput = wait.until(ExpectedConditions.elementToBeClickable(departmentNameInput));
        deptInput.clear();
        deptInput.sendKeys(validName);

        // Pause to observe entered valid department name
        pause(STEP_DELAY);

        String enteredValue = deptInput.getAttribute("value");
        Assert.assertEquals(enteredValue, validName, "The field value does not match the entered department name!");

        boolean hasError = false;
        try {
            WebElement error = driver.findElement(fieldValidationError);
            hasError = error.isDisplayed();
        } catch (Exception ignored) {}
        Assert.assertFalse(hasError, "Unexpected validation error displayed for valid input!");
    }

    // =========================================================================
    // SCENARIO 2: ADD_DEP_003 — Generate a Unique Department Name Using UUID
    // =========================================================================
    @Test(priority = 2, description = "ADD_DEP_003: Generate a Unique Department Name Using UUID")
    public void ADD_DEP_003_generateUniqueDepartmentNameUsingUUID() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        loginAndNavigateToAddDept(wait);

        String departmentName = "QA_Department_" 
                + java.util.UUID.randomUUID().toString().substring(0, 8);
        System.out.println("Generated Dynamic Department Name: " + departmentName);

        WebElement deptInput = wait.until(ExpectedConditions.elementToBeClickable(departmentNameInput));
        deptInput.clear();
        deptInput.sendKeys(departmentName);

        // Pause to observe the generated UUID name typed into the field
        pause(STEP_DELAY);

        String enteredValue = deptInput.getAttribute("value");
        Assert.assertEquals(enteredValue, departmentName, "Field does not contain the generated UUID department name!");
        Assert.assertTrue(departmentName.startsWith("QA_Department_"), "Department name prefix is invalid!");
        Assert.assertEquals(departmentName.length(), 22, "Department name length does not match expected format!");
    }

    // =========================================================================
    // SCENARIO 3: ADD_DEP_004 — Save the Department Successfully
    // =========================================================================
    @Test(priority = 3, description = "ADD_DEP_004: Save the Department Successfully")
    public void ADD_DEP_004_saveDepartmentSuccessfully() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        loginAndNavigateToAddDept(wait);

        String departmentName = "QA_Department_" 
                + java.util.UUID.randomUUID().toString().substring(0, 8);
        System.out.println("Creating Department: " + departmentName);

        WebElement deptInput = wait.until(ExpectedConditions.elementToBeClickable(departmentNameInput));
        deptInput.clear();
        deptInput.sendKeys(departmentName);

        // Pause so user can clearly see the complete value before clicking Save
        pause(STEP_DELAY);

        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
        saveBtn.click();

        // Verify success message / confirmation
        try {
            WebElement successMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(successAlert));
            System.out.println("Success Notification: " + successMessage.getText());
            Assert.assertTrue(successMessage.isDisplayed(), "Department creation success message is not displayed!");
            // Pause to observe the success toast message
            pause(MESSAGE_DELAY);
        } catch (Exception e) {
            WebElement createdDept = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(text(), '" + departmentName + "')]"))
            );
            System.out.println("Verified department in list: " + createdDept.getText());
            Assert.assertTrue(createdDept.isDisplayed(), "Saved department was not found in the confirmation listing!");
            pause(MESSAGE_DELAY);
        }
    }

    // =========================================================================
    // SCENARIO 4: ADD_DEP_010 — Submit With a Blank Department Name
    // =========================================================================
    @Test(priority = 4, description = "ADD_DEP_010: Submit With a Blank Department Name")
    public void ADD_DEP_010_submitWithBlankDepartmentName() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        loginAndNavigateToAddDept(wait);

        WebElement deptInput = wait.until(ExpectedConditions.elementToBeClickable(departmentNameInput));
        deptInput.clear();

        // Pause to observe that the field is blank before clicking Save
        pause(STEP_DELAY);

        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
        saveBtn.click();

        // Verify validation message / required field state
        boolean isValidationTriggered = false;
        try {
            WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(fieldValidationError));
            System.out.println("Blank Field Validation Error: " + errorMsg.getText());
            isValidationTriggered = errorMsg.isDisplayed();
            // Pause to observe the blank-field validation message
            pause(MESSAGE_DELAY);
        } catch (Exception e) {
            String validationMsg = deptInput.getAttribute("validationMessage");
            String ariaInvalid = deptInput.getAttribute("aria-invalid");
            if ((validationMsg != null && !validationMsg.isEmpty()) || "true".equals(ariaInvalid)) {
                isValidationTriggered = true;
                pause(MESSAGE_DELAY);
            }
        }
        Assert.assertTrue(isValidationTriggered, "Required-field validation was not triggered for blank submission!");
    }

    // =========================================================================
    // SCENARIO 5: ADD_DEP_012 — Submit a Duplicate Department Name
    // =========================================================================
    @Test(priority = 5, description = "ADD_DEP_012: Submit a Duplicate Department Name")
    public void ADD_DEP_012_submitDuplicateDepartmentName() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        loginAndNavigateToAddDept(wait);

        String existingDepartmentName = "HR";

        WebElement deptInput = wait.until(ExpectedConditions.elementToBeClickable(departmentNameInput));
        deptInput.clear();
        deptInput.sendKeys(existingDepartmentName);

        // Pause so user can clearly see "HR" entered before clicking Save
        pause(STEP_DELAY);

        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
        saveBtn.click();

        // Verify duplicate validation message
        try {
            WebElement duplicateMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(duplicateAlert));
            System.out.println("Duplicate Validation Message: " + duplicateMsg.getText());
            Assert.assertTrue(duplicateMsg.isDisplayed(), "Duplicate validation alert was not displayed!");
            // Pause to observe the duplicate-name error message
            pause(MESSAGE_DELAY);
        } catch (Exception e) {
            WebElement errorHelper = wait.until(ExpectedConditions.visibilityOfElementLocated(fieldValidationError));
            System.out.println("Duplicate Field Error: " + errorHelper.getText());
            Assert.assertTrue(errorHelper.isDisplayed(), "Duplicate validation message was not displayed!");
            pause(MESSAGE_DELAY);
        }
    }

    // =========================================================================
    // SCENARIO 6: ADD_DEP_014 — Enter a Department Name Exceeding Maximum Length
    // =========================================================================
    @Test(priority = 6, description = "ADD_DEP_014: Enter a Department Name Exceeding Maximum Allowed Length")
    public void ADD_DEP_014_enterDepartmentNameExceedingMaxLength() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        loginAndNavigateToAddDept(wait);

        WebElement deptInput = wait.until(ExpectedConditions.elementToBeClickable(departmentNameInput));

        String maxLengthAttr = deptInput.getAttribute("maxlength");
        int maxAllowedLength = (maxLengthAttr != null && !maxLengthAttr.isEmpty()) 
                ? Integer.parseInt(maxLengthAttr) 
                : CONFIGURED_MAX_LENGTH;

        String overlengthName = "A".repeat(maxAllowedLength + 10);
        deptInput.clear();
        deptInput.sendKeys(overlengthName);

        // Pause so user can observe the long string entered in the input field
        pause(STEP_DELAY);

        String enteredValue = deptInput.getAttribute("value");

        if (enteredValue.length() <= maxAllowedLength) {
            System.out.println("Field restricted input at length: " + enteredValue.length());
            Assert.assertEquals(enteredValue.length(), maxAllowedLength, "Field permitted characters beyond maximum allowed length!");
            pause(MESSAGE_DELAY);
        } else {
            WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
            saveBtn.click();

            WebElement errorMsg = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[contains(@class, 'MuiAlert-message') or @role='alert' or contains(@class, 'Mui-error') or contains(@class, 'helper-text')]")
                )
            );
            System.out.println("Overlength validation message: " + errorMsg.getText());
            Assert.assertTrue(errorMsg.isDisplayed(), "Overlength validation message was not displayed!");
            pause(MESSAGE_DELAY);
        }
    }
}

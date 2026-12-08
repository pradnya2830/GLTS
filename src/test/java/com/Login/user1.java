package com.Login;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import com.utility.Baseclass;
import io.github.bonigarcia.wdm.WebDriverManager;

/**
 * ============================================================================
 * UserTest - User Management Automation Suite
 * ============================================================================
 * Comprehensive automation scenarios for GLTS User Module:
 *  1. Valid User Creation: Successfully registers a new unique user and verifies in listing
 *  2. Already Existing User (Duplicate): Submitting an existing user's email displays "Email is already in use"
 *  3. Empty Form Mandatory Validation: Empty submission surfaces all 6 mandatory field errors
 *  4. Invalid Email Format Validation: Invalid email pattern displays "Enter a valid email address"
 *  5. Cancel / Dismiss: Discards form input and safely returns to listing table without persisting
 *
 * Requirements Preserved:
 *  - Self-contained single test class.
 *  - Reuses Baseclass.java for browser driver setup.
 *  - Single browser launch & login in @BeforeClass.
 *  - Clean state reset in @AfterMethod.
 *  - Configurable visual pause (VISUAL_DELAY_MS = 1000) for observation.
 */
public class user1 extends Baseclass {

    public static final String USERS_LISTING_URL = "https://gltsadmin.dev.metaphi.in/admin/user-management/users";
    public static final String NEW_USER_URL = "https://gltsadmin.dev.metaphi.in/admin/user-management/users/new";
    public static final String EXISTING_ADMIN_EMAIL = "admin@gmail.com";
    public static final long VISUAL_DELAY_MS = 1000;

    private WebDriverWait wait;
    private Actions actions;

    // =========================================================================
    // LOCATORS
    // =========================================================================

    // Login Locators
    private final By emailInput = By.xpath("//input[@type='email']");
    private final By passwordInput = By.xpath("//input[@type='password']");
    private final By loginButton = By.xpath("//button[normalize-space()='Login']");

    // Listing Page Elements
    private final By addUserButton = By.xpath("//button[normalize-space()='Add User']");
    private final By searchInput = By.xpath("//input[contains(@placeholder, 'Search name, email, phone') or contains(@placeholder, 'Search')]");
    private final By userTable = By.tagName("table");
    private final By tableRows = By.xpath("//tbody/tr[not(contains(@class, 'MuiTableRow-empty'))]");
    private final By emptyStateMessage = By.xpath("//*[contains(text(),'No records found') or contains(text(),'No data') or contains(text(),'No users')]");

    // Create User Form Fields
    private final By fullNameInput = By.xpath("//input[@placeholder='Enter full name']");
    private final By userTypeDropdown = By.xpath("//label[contains(text(),'User type')]/..//div[contains(@class,'MuiSelect-select')] | //label[contains(text(),'User type')]/following::div[contains(@class,'MuiSelect-select')][1]");
    private final By userEmailInput = By.xpath("//input[@placeholder='name@company.com']");
    private final By phoneInput = By.xpath("//input[@placeholder='+91 98765 43210']");
    private final By employeeIdInput = By.xpath("//input[@placeholder='e.g. GLTS-014']");
    private final By departmentDropdown = By.xpath("//label[contains(text(),'Department')]/..//div[contains(@class,'MuiSelect-select')] | //label[contains(text(),'Department')]/following::div[contains(@class,'MuiSelect-select')][1]");
    private final By teamDropdown = By.xpath("//label[contains(text(),'Team')]/..//div[contains(@class,'MuiSelect-select')] | //label[contains(text(),'Team')]/following::div[contains(@class,'MuiSelect-select')][1]");
    private final By designationInput = By.xpath("//input[@placeholder='e.g. Operations Manager']");
    private final By createUserSubmitButton = By.xpath("//button[normalize-space()='Create user']");
    private final By cancelButton = By.xpath("//button[normalize-space()='Cancel']");

    // Validation & Alert Messages
    private final By fieldValidationErrors = By.xpath("//*[contains(@class,'Mui-error') or contains(@class,'MuiFormHelperText-root') or contains(@class,'MuiTypography-body2')]");
    private final By alreadyExistsMessage = By.xpath("//*[contains(text(),'already in use') or contains(text(),'already exists') or contains(text(),'already exist')]");
    private final By dropdownOptions = By.xpath("//li[@role='option'][not(contains(text(),'Select'))]");

    public user1() {
        super();
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    private void visualPause() {
        if (VISUAL_DELAY_MS > 0) {
            try {
                Thread.sleep(VISUAL_DELAY_MS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void waitForTableToLoad() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(userTable));
    }

    /**
     * Safely selects an option from a Material UI Select dropdown.
     */
    private void selectDropdownOption(By dropdownLocator, String optionTextToMatch) {
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(dropdownLocator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", dropdown);
        visualPause();
        actions.moveToElement(dropdown).click().perform();

        if (optionTextToMatch != null && !optionTextToMatch.isEmpty()) {
            By optionLocator = By.xpath("//li[@role='option' and contains(normalize-space(), '" + optionTextToMatch + "')]");
            WebElement option = wait.until(ExpectedConditions.elementToBeClickable(optionLocator));
            actions.moveToElement(option).click().perform();
        } else {
            List<WebElement> options = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(dropdownOptions));
            Assert.assertFalse(options.isEmpty(), "Dropdown must contain at least one selectable option");
            WebElement firstOption = options.get(0);
            actions.moveToElement(firstOption).click().perform();
        }
        visualPause();
    }

    /**
     * Searches for a user in the listing table.
     */
    private void searchUser(String query) {
        WebElement searchField = wait.until(ExpectedConditions.elementToBeClickable(searchInput));
        searchField.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (query != null && !query.isEmpty()) {
            searchField.sendKeys(query);
        }
        visualPause();
        waitForTableToLoad();
    }

    /**
     * Checks if a validation error matching text is currently displayed.
     */
    private boolean isValidationErrorPresent(String expectedErrorText) {
        List<WebElement> errors = driver.findElements(fieldValidationErrors);
        for (WebElement err : errors) {
            if (err.isDisplayed() && err.getText().trim().contains(expectedErrorText)) {
                return true;
            }
        }
        return false;
    }

    private void resetToUserListing() {
        if (!driver.getCurrentUrl().equals(USERS_LISTING_URL)) {
            driver.get(USERS_LISTING_URL);
            visualPause();
        }
        waitForTableToLoad();
    }

    // =========================================================================
    // LIFECYCLE MANAGEMENT (One browser launch, One login)
    // =========================================================================

    @Override
    @BeforeMethod
    public void setup() {
        // No-op: Single session managed in @BeforeClass
    }

    @Override
    @AfterMethod
    public void tearDown() {
        resetToUserListing();
    }

    @BeforeClass(alwaysRun = true)
    public void setUpSuiteAndLogin() {
        System.out.println("\n=======================================================");
        System.out.println("SUITE SETUP: Launching Browser & Logging in for User Module");
        System.out.println("=======================================================");

        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        actions = new Actions(driver);

        driver.get("https://gltsadmin.dev.metaphi.in/");

        System.out.println("ACTION: Performing login for admin@gmail.com");
        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput));
        email.clear();
        email.sendKeys("admin@gmail.com");

        WebElement pass = driver.findElement(passwordInput);
        pass.clear();
        pass.sendKeys("admin123");

        WebElement loginBtn = driver.findElement(loginButton);
        loginBtn.click();

        visualPause();
        wait.until(ExpectedConditions.urlContains("/admin"));

        System.out.println("ACTION: Navigating to User & Permission listing page");
        driver.get(USERS_LISTING_URL);
        visualPause();
        waitForTableToLoad();

        System.out.println("SUITE SETUP COMPLETED: User Module is ready\n");
    }

    @AfterClass(alwaysRun = true)
    public void tearDownSuite() {
        System.out.println("\n=======================================================");
        System.out.println("SUITE TEARDOWN: Closing Browser Session");
        System.out.println("=======================================================");
        if (driver != null) {
            driver.quit();
        }
    }

    // =========================================================================
    // AUTOMATION SCENARIOS
    // =========================================================================

    @Test(priority = 1, description = "Add User - Valid: Successfully creates a new user and verifies in listing")
    public void test01_CreateUserValid() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 1. Valid User Creation Flow");
        System.out.println("-------------------------------------------------------");

        System.out.println("ACTION: Clicking 'Add User' button");
        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(addUserButton));
        addBtn.click();
        visualPause();
        wait.until(ExpectedConditions.urlContains("/new"));

        String uniqueSuffix = UUID.randomUUID().toString().substring(0, 6);
        String testFullName = "QA User " + uniqueSuffix;
        String testEmail = "qa_user_" + uniqueSuffix + "@metaphi.test";
        String testPhone = "9876543210";
        String testEmpId = "EMP" + uniqueSuffix.toUpperCase();
        String testDesignation = "Automation Engineer";

        System.out.println("ACTION: Filling user creation form:");
        System.out.println(" - Full Name: " + testFullName);
        System.out.println(" - Email: " + testEmail);
        System.out.println(" - Phone: " + testPhone);
        System.out.println(" - Employee ID: " + testEmpId);
        System.out.println(" - Designation: " + testDesignation);

        // 1. Full Name
        WebElement nameField = wait.until(ExpectedConditions.elementToBeClickable(fullNameInput));
        nameField.clear();
        nameField.sendKeys(testFullName);
        visualPause();

        // 2. User Type (Staff)
        selectDropdownOption(userTypeDropdown, "Staff");

        // 3. Email
        WebElement emailField = wait.until(ExpectedConditions.elementToBeClickable(userEmailInput));
        emailField.clear();
        emailField.sendKeys(testEmail);
        visualPause();

        // 4. Phone Number
        WebElement phoneField = wait.until(ExpectedConditions.elementToBeClickable(phoneInput));
        phoneField.clear();
        phoneField.sendKeys(testPhone);
        visualPause();

        // 5. Employee ID
        WebElement empIdField = wait.until(ExpectedConditions.elementToBeClickable(employeeIdInput));
        empIdField.clear();
        empIdField.sendKeys(testEmpId);
        visualPause();

        // 6. Department (Select first available)
        selectDropdownOption(departmentDropdown, null);

        // 7. Team (Select first available)
        selectDropdownOption(teamDropdown, null);

        // 8. Designation
        WebElement desigField = wait.until(ExpectedConditions.elementToBeClickable(designationInput));
        desigField.clear();
        desigField.sendKeys(testDesignation);
        visualPause();

        // 9. Submit Form
        System.out.println("ACTION: Submitting Create user form");
        WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(createUserSubmitButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", submitBtn);
        submitBtn.click();
        visualPause();

        // 10. Verify Redirection
        System.out.println("ACTION: Verifying creation redirection / user details page");
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlContains("/users/"),
            ExpectedConditions.urlToBe(USERS_LISTING_URL)
        ));
        System.out.println("ACTION: Current URL after submit: " + driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("/users"), "Submission must navigate to user details or listing page");

        // 11. Verify User Appears in Listing Table via Search
        System.out.println("ACTION: Navigating to User Listing and searching for newly created user: " + testEmail);
        driver.get(USERS_LISTING_URL);
        visualPause();
        waitForTableToLoad();

        searchUser(testEmail);
        List<WebElement> matchingRows = driver.findElements(tableRows);
        Assert.assertFalse(matchingRows.isEmpty(), "Newly created user must appear in listing search results");

        String rowContent = matchingRows.get(0).getText();
        System.out.println("ACTION: Found user row in listing: " + rowContent.replace("\n", " | "));
        Assert.assertTrue(rowContent.contains(testFullName) || rowContent.contains(testEmail),
            "User table row must contain created user's name or email");

        System.out.println("TEST PASSED: Valid user created and verified in listing successfully");
    }

    @Test(priority = 2, description = "Add User - Already Existing: Submitting an existing user's email displays 'Email is already in use'")
    public void test02_CreateUserAlreadyExisting() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 2. Already Existing / Duplicate User Creation Scenario");
        System.out.println("-------------------------------------------------------");

        System.out.println("ACTION: Navigating to Add User form");
        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(addUserButton));
        addBtn.click();
        visualPause();
        wait.until(ExpectedConditions.urlContains("/new"));

        System.out.println("ACTION: Entering existing user email: '" + EXISTING_ADMIN_EMAIL + "'");
        WebElement nameField = wait.until(ExpectedConditions.elementToBeClickable(fullNameInput));
        nameField.clear();
        nameField.sendKeys("Existing User Duplicate");
        visualPause();

        selectDropdownOption(userTypeDropdown, "Staff");

        WebElement emailField = wait.until(ExpectedConditions.elementToBeClickable(userEmailInput));
        emailField.clear();
        emailField.sendKeys(EXISTING_ADMIN_EMAIL);
        visualPause();

        WebElement phoneField = wait.until(ExpectedConditions.elementToBeClickable(phoneInput));
        phoneField.clear();
        phoneField.sendKeys("9876543210");
        visualPause();

        selectDropdownOption(departmentDropdown, null);
        selectDropdownOption(teamDropdown, null);

        WebElement desigField = wait.until(ExpectedConditions.elementToBeClickable(designationInput));
        desigField.clear();
        desigField.sendKeys("Quality Analyst");
        visualPause();

        System.out.println("ACTION: Submitting form with duplicate/already existing email");
        WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(createUserSubmitButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", submitBtn);
        submitBtn.click();
        visualPause();

        System.out.println("ACTION: Verifying error message 'Email is already in use' is displayed");
        WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(alreadyExistsMessage));
        String actualError = errorMsg.getText().trim();
        System.out.println("ACTION: Detected error message: '" + actualError + "'");
        Assert.assertTrue(actualError.contains("already in use") || actualError.contains("already exists"),
            "Application must display duplicate error message (e.g. 'Email is already in use')");

        // Verify user stays on creation form and is not redirected
        Assert.assertTrue(driver.getCurrentUrl().contains("/new"), "User must remain on creation page on duplicate error");
        System.out.println("TEST PASSED: Already existing user duplicate error verified successfully");
    }

    @Test(priority = 3, description = "Add User - Validation: Empty form submission triggers mandatory field errors")
    public void test03_EmptyFormMandatoryValidation() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 3. Add User - Mandatory Field Validations");
        System.out.println("-------------------------------------------------------");

        if (!driver.getCurrentUrl().contains("/new")) {
            driver.get(NEW_USER_URL);
            visualPause();
        }

        System.out.println("ACTION: Submitting empty form by clicking 'Create user'");
        WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(createUserSubmitButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", submitBtn);
        submitBtn.click();
        visualPause();

        System.out.println("ACTION: Verifying required field validation messages");
        Assert.assertTrue(isValidationErrorPresent("Full name is required"), "Validation for 'Full name is required' must be visible");
        Assert.assertTrue(isValidationErrorPresent("User type is required"), "Validation for 'User type is required' must be visible");
        Assert.assertTrue(isValidationErrorPresent("Email is required"), "Validation for 'Email is required' must be visible");
        Assert.assertTrue(isValidationErrorPresent("Department is required"), "Validation for 'Department is required' must be visible");
        Assert.assertTrue(isValidationErrorPresent("Team is required"), "Validation for 'Team is required' must be visible");
        Assert.assertTrue(isValidationErrorPresent("Designation is required"), "Validation for 'Designation is required' must be visible");

        System.out.println("TEST PASSED: All mandatory field validation errors displayed correctly");
    }

    @Test(priority = 4, description = "Add User - Validation: Invalid email format triggers error")
    public void test04_InvalidEmailFormatValidation() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 4. Add User - Invalid Email Format Validation");
        System.out.println("-------------------------------------------------------");

        if (!driver.getCurrentUrl().contains("/new")) {
            driver.get(NEW_USER_URL);
            visualPause();
        }

        System.out.println("ACTION: Entering invalid email format: 'invalid-email-test'");
        WebElement emailField = wait.until(ExpectedConditions.elementToBeClickable(userEmailInput));
        emailField.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        emailField.sendKeys("invalid-email-test");
        visualPause();

        System.out.println("ACTION: Clicking 'Create user' button");
        WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(createUserSubmitButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", submitBtn);
        submitBtn.click();
        visualPause();

        System.out.println("ACTION: Checking for 'Enter a valid email address' validation");
        Assert.assertTrue(isValidationErrorPresent("Enter a valid email address"), "Expected error 'Enter a valid email address' must be visible");

        System.out.println("TEST PASSED: Invalid email format validation verified successfully");
    }

    @Test(priority = 5, description = "Add User - Cancel: Clicking Cancel discards form and returns to User Listing")
    public void test05_CancelAndDismissForm() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 5. Add User - Cancel & Dismiss Form");
        System.out.println("-------------------------------------------------------");

        if (!driver.getCurrentUrl().contains("/new")) {
            driver.get(NEW_USER_URL);
            visualPause();
        }

        String draftName = "Draft_User_" + UUID.randomUUID().toString().substring(0, 5);
        System.out.println("ACTION: Entering draft full name: " + draftName);
        WebElement nameField = wait.until(ExpectedConditions.elementToBeClickable(fullNameInput));
        nameField.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        nameField.sendKeys(draftName);
        visualPause();

        System.out.println("ACTION: Clicking Cancel button");
        WebElement cancelBtn = wait.until(ExpectedConditions.elementToBeClickable(cancelButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", cancelBtn);
        cancelBtn.click();
        visualPause();

        System.out.println("ACTION: Verifying navigation back to user listing table");
        wait.until(ExpectedConditions.urlToBe(USERS_LISTING_URL));
        Assert.assertEquals(driver.getCurrentUrl(), USERS_LISTING_URL, "User must be navigated back to user listing page");

        System.out.println("ACTION: Verifying draft user is not saved");
        searchUser(draftName);
        int rows = driver.findElements(tableRows).size();
        boolean noRecords = !driver.findElements(emptyStateMessage).isEmpty() || rows == 0;
        Assert.assertTrue(noRecords, "Cancelled draft user must not be present in table");

        System.out.println("TEST PASSED: Cancel and dismiss verified successfully");
    }
}

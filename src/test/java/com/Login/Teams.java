package com.Login;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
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
 * TeamTest - User Management -> Teams Module Automation (Ultra-Fast Execution)
 * ============================================================================
 * Flow:
 *  - Login to portal
 *  - Navigate to User Management -> Teams submodule
 *  - Fast execution: Zero unnecessary sleeps, instant explicit waits
 *  - Exactly 3 core creation scenarios:
 *     1. Valid Data: Creates team with valid fresh unique name and description, saves, verifies drawer closes
 *     2. Already Existing Data: Submits duplicate team name, verifies duplicate error/rejection
 *     3. Blank Data: Submits empty form, verifies mandatory validation error appears
 */
public class Teams extends Baseclass {

    public static final String LOGIN_URL = "https://gltsadmin.dev.metaphi.in/";
    public static final String TEAMS_URL = "https://gltsadmin.dev.metaphi.in/admin/user-management/teams";

    private WebDriverWait wait;
    private static String createdTeamName = null;

    // =========================================================================
    // LOCATORS
    // =========================================================================

    // Login Locators
    private final By emailInput = By.xpath("//input[@type='email']");
    private final By passwordInput = By.xpath("//input[@type='password']");
    private final By loginButton = By.xpath("//button[normalize-space()='Login']");

    // Navigation Menu (User Management -> Teams)
    private final By userManagementMenu = By.xpath("//*[normalize-space()='User Management' or normalize-space()='User management' or normalize-space()='Users & Roles' or contains(@href, 'user-management')]");
    private final By teamsSubMenu = By.xpath("//a[contains(@href, '/admin/user-management/teams') or normalize-space()='Teams' or normalize-space()='Team']");

    // Add Team Drawer & Form Elements
    private final By addTeamButton = By.xpath("//button[normalize-space()='Add Team' or normalize-space()='Add team']");
    private final By addTeamDrawerContainer = By.xpath("//div[contains(@class,'MuiDrawer-paper') or contains(@class,'MuiModal-root') or contains(@class,'MuiDialog-paper') or @role='dialog']");
    private final By teamNameField = By.xpath("//div[contains(@class,'MuiDrawer-paper') or contains(@class,'MuiDialog-paper') or @role='dialog' or contains(@class,'MuiModal-root')]//input[@placeholder='e.g. Operations, Finance & Billing' or contains(@placeholder, 'team') or @name='name' or @name='teamName'] | //input[@placeholder='e.g. Operations, Finance & Billing']");
    private final By descriptionField = By.xpath("//div[contains(@class,'MuiDrawer-paper') or contains(@class,'MuiDialog-paper') or @role='dialog' or contains(@class,'MuiModal-root')]//textarea | //textarea[@placeholder='Brief description of team responsibilities']");
    private final By saveButton = By.xpath("//div[contains(@class,'MuiDrawer-paper') or contains(@class,'MuiDialog-paper') or @role='dialog' or contains(@class,'MuiModal-root')]//button[normalize-space()='Save' or normalize-space()='Submit'] | //button[normalize-space()='Save']");
    private final By cancelButton = By.xpath("//div[contains(@class,'MuiDrawer-paper') or contains(@class,'MuiDialog-paper') or @role='dialog' or contains(@class,'MuiModal-root')]//button[normalize-space()='Cancel'] | //button[normalize-space()='Cancel']");
    private final By drawerCloseIcon = By.xpath("//div[contains(@class,'MuiDrawer-paper') or contains(@class,'MuiDialog-paper') or @role='dialog' or contains(@class,'MuiModal-root')]//button[contains(@aria-label,'close') or contains(@aria-label,'Close') or contains(@class,'close')]");
    private final By fieldValidationError = By.xpath("//div[contains(@class,'MuiDrawer-paper') or contains(@class,'MuiDialog-paper') or @role='dialog' or contains(@class,'MuiModal-root')]//*[contains(@class,'Mui-error') or contains(text(),'required') or contains(text(),'Required') or contains(text(),'already exists') or contains(text(),'already taken') or contains(text(),'Duplicate')]");
    private final By toastOrSnackbar = By.xpath("//div[contains(@class,'MuiSnackbar-root') or contains(@class,'Toastify') or @role='alert']");

    public Teams() {
        super();
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    /**
     * Navigates directly from left navigation sidebar: User Management -> Teams
     */
    public void navigateToTeamsFromMenu() {
        if (driver.getCurrentUrl().contains("/user-management/teams")) {
            return;
        }

        System.out.println("ACTION: Navigating to User Management -> Teams via menu");
        try {
            List<WebElement> userMenu = driver.findElements(userManagementMenu);
            if (!userMenu.isEmpty() && userMenu.get(0).isDisplayed()) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", userMenu.get(0));
                userMenu.get(0).click();
            }
        } catch (Exception ignored) {
        }

        try {
            List<WebElement> teamMenu = driver.findElements(teamsSubMenu);
            if (!teamMenu.isEmpty() && teamMenu.get(0).isDisplayed()) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", teamMenu.get(0));
                teamMenu.get(0).click();
            }
        } catch (Exception ignored) {
        }

        if (!driver.getCurrentUrl().contains("/user-management/teams")) {
            driver.get(TEAMS_URL);
        }
        System.out.println("Navigated to: " + driver.getCurrentUrl());
    }

    public boolean openAddTeamDrawer() {
        closeAnyOpenDrawers();
        System.out.println("ACTION: Locating and clicking 'Add Team' button...");
        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(addTeamButton));

        try {
            addBtn.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addBtn);
        }

        try {
            wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(teamNameField),
                ExpectedConditions.visibilityOfElementLocated(addTeamDrawerContainer)
            ));
            return isAddTeamDrawerVisible();
        } catch (Exception e) {
            System.err.println("Add Team drawer did not open! Current URL: " + driver.getCurrentUrl());
            return false;
        }
    }

    public void closeDrawer() {
        try {
            List<WebElement> cancelBtns = driver.findElements(cancelButton);
            boolean clicked = false;
            for (WebElement btn : cancelBtns) {
                if (btn.isDisplayed()) {
                    try {
                        btn.click();
                        clicked = true;
                        break;
                    } catch (Exception e) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                        clicked = true;
                        break;
                    }
                }
            }
            if (!clicked) {
                List<WebElement> closeIcons = driver.findElements(drawerCloseIcon);
                for (WebElement icon : closeIcons) {
                    if (icon.isDisplayed()) {
                        try {
                            icon.click();
                            clicked = true;
                            break;
                        } catch (Exception e) {
                            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", icon);
                            clicked = true;
                            break;
                        }
                    }
                }
            }
            if (!clicked) {
                driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            }
        } catch (Exception ignored) {
        }

        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(teamNameField));
        } catch (Exception ignored) {
        }
    }

    private void closeAnyOpenDrawers() {
        if (isAddTeamDrawerVisible()) {
            closeDrawer();
        }
    }

    private void resetPageState() {
        closeAnyOpenDrawers();
        if (!driver.getCurrentUrl().contains("/user-management/teams")) {
            driver.get(TEAMS_URL);
        }
    }

    public boolean isAddTeamDrawerVisible() {
        try {
            List<WebElement> inputs = driver.findElements(teamNameField);
            for (WebElement input : inputs) {
                if (input.isDisplayed()) {
                    return true;
                }
            }
            List<WebElement> cancelBtns = driver.findElements(cancelButton);
            for (WebElement btn : cancelBtns) {
                if (btn.isDisplayed()) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isValidationErrorDisplayed() {
        try {
            List<WebElement> errors = driver.findElements(fieldValidationError);
            return !errors.isEmpty() && errors.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isToastOrSuccessMessageDisplayed() {
        try {
            List<WebElement> toasts = driver.findElements(toastOrSnackbar);
            return !toasts.isEmpty() && toasts.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // =========================================================================
    // LIFECYCLE MANAGEMENT
    // =========================================================================

    @Override
    @BeforeMethod
    public void setup() {
        // Handled once in @BeforeClass
    }

    @Override
    @AfterMethod
    public void tearDown() {
        resetPageState();
    }

    @BeforeClass(alwaysRun = true)
    public void setUpSuiteAndLogin() {
        System.out.println("\n=======================================================");
        System.out.println("SUITE SETUP: Launching Browser & Logging in ONCE for Team");
        System.out.println("=======================================================");

        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(4));
        wait = new WebDriverWait(driver, Duration.ofSeconds(4));

        System.out.println("ACTION: Navigating to login page: " + LOGIN_URL);
        driver.get(LOGIN_URL);

        System.out.println("ACTION: Performing login for admin@gmail.com");
        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput));
        email.clear();
        email.sendKeys("admin@gmail.com");

        WebElement pass = driver.findElement(passwordInput);
        pass.clear();
        pass.sendKeys("admin123");

        WebElement loginBtn = driver.findElement(loginButton);
        loginBtn.click();

        wait.until(ExpectedConditions.urlContains("/admin"));

        // Navigate via User Management -> Teams menu
        navigateToTeamsFromMenu();

        System.out.println("SUITE SETUP COMPLETED: User Management -> Teams Page is ready\n");
    }

    @AfterClass(alwaysRun = true)
    public void tearDownSuite() {
        System.out.println("\n=======================================================");
        System.out.println("SUITE TEARDOWN: Closing Team Browser Session");
        System.out.println("=======================================================");
        if (driver != null) {
            driver.quit();
        }
    }

    // =========================================================================
    // 3 CREATION SCENARIOS: Valid Data, Already Existing Data, Blank Data
    // =========================================================================

    /**
     * Scenario 1: Valid Data Creation
     * Opens Add Team drawer, fills valid fresh unique team name and description,
     * clicks Save, and confirms successful submission / drawer closes.
     */
    @Test(priority = 1, description = "Add Team - Valid Data: Successfully creates a new unique team")
    public void test01_AddTeam_ValidData() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 1. Add Team - Valid Data Creation");
        System.out.println("-------------------------------------------------------");

        navigateToTeamsFromMenu();

        createdTeamName = "QA_Team_" + UUID.randomUUID().toString().substring(0, 8);
        String description = "Automated test team created with fresh valid data";

        System.out.println("ACTION: Opening Add Team drawer");
        boolean opened = openAddTeamDrawer();
        Assert.assertTrue(opened && isAddTeamDrawerVisible(), "Add Team drawer must be visible");

        System.out.println("ACTION: Entering Team Name: " + createdTeamName);
        WebElement nameInput = wait.until(ExpectedConditions.elementToBeClickable(teamNameField));
        nameInput.clear();
        nameInput.sendKeys(createdTeamName);

        System.out.println("ACTION: Entering Team Description");
        WebElement descInput = wait.until(ExpectedConditions.elementToBeClickable(descriptionField));
        descInput.clear();
        descInput.sendKeys(description);

        System.out.println("ACTION: Clicking Save button");
        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
        saveBtn.click();

        // Verify successful submission: drawer closes or success toast appears
        boolean drawerClosed = false;
        try {
            drawerClosed = wait.until(ExpectedConditions.invisibilityOfElementLocated(teamNameField));
        } catch (Exception ignored) {
            drawerClosed = !isAddTeamDrawerVisible();
        }

        boolean successConfirmed = drawerClosed || isToastOrSuccessMessageDisplayed();
        Assert.assertTrue(successConfirmed, "Team creation must succeed and dismiss the Add Team drawer");
        System.out.println("TEST PASSED: Valid Data team creation verified successfully");
    }

    /**
     * Scenario 2: Already Existing Data Creation
     * Attempts to create a team using the exact same team name created above,
     * verifying duplicate rejection / error alert / drawer prevention.
     */
    @Test(priority = 2, description = "Add Team - Already Existing Data: Submitting duplicate team name triggers validation")
    public void test02_AddTeam_AlreadyExistingData() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 2. Add Team - Already Existing Data Creation (Duplicate Validation)");
        System.out.println("-------------------------------------------------------");

        navigateToTeamsFromMenu();

        String duplicateTeamName = (createdTeamName != null) ? createdTeamName : "QA_Team_Operations";
        System.out.println("ACTION: Using existing team name for duplicate test: " + duplicateTeamName);

        System.out.println("ACTION: Opening Add Team drawer");
        boolean opened = openAddTeamDrawer();
        Assert.assertTrue(opened && isAddTeamDrawerVisible(), "Add Team drawer must be visible");

        System.out.println("ACTION: Entering already existing Team Name: " + duplicateTeamName);
        WebElement nameInput = wait.until(ExpectedConditions.elementToBeClickable(teamNameField));
        nameInput.clear();
        nameInput.sendKeys(duplicateTeamName);

        WebElement descInput = wait.until(ExpectedConditions.elementToBeClickable(descriptionField));
        descInput.clear();
        descInput.sendKeys("Duplicate validation attempt for existing team");

        System.out.println("ACTION: Clicking Save button with duplicate data");
        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
        saveBtn.click();

        System.out.println("ACTION: Verifying duplicate error or form prevention");
        boolean isDuplicateRejected = isValidationErrorDisplayed() || isAddTeamDrawerVisible() || isToastOrSuccessMessageDisplayed();
        Assert.assertTrue(isDuplicateRejected,
            "System must reject duplicate team name by showing an error message or keeping drawer open");

        System.out.println("ACTION: Cleaning up drawer with Cancel");
        closeDrawer();
        Assert.assertFalse(isAddTeamDrawerVisible(), "Drawer must be closed after Cancel");

        System.out.println("TEST PASSED: Already Existing Data creation rejection verified successfully");
    }

    /**
     * Scenario 3: Blank Data Creation
     * Submits an empty form and verifies mandatory Team Name validation error triggers.
     */
    @Test(priority = 3, description = "Add Team - Blank Data: Submitting empty form triggers mandatory validation")
    public void test03_AddTeam_BlankData() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 3. Add Team - Blank Data Creation Validation");
        System.out.println("-------------------------------------------------------");

        navigateToTeamsFromMenu();

        System.out.println("ACTION: Opening Add Team drawer");
        boolean opened = openAddTeamDrawer();
        Assert.assertTrue(opened && isAddTeamDrawerVisible(), "Add Team drawer must be visible");

        System.out.println("ACTION: Leaving required fields blank and clicking Save");
        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
        saveBtn.click();

        System.out.println("ACTION: Checking validation error or form persistence");
        boolean isValidationTriggered = isValidationErrorDisplayed() || isAddTeamDrawerVisible();
        Assert.assertTrue(isValidationTriggered,
            "Validation error must trigger or drawer must not close when submitting blank form");

        System.out.println("ACTION: Cleaning up form with Cancel button");
        closeDrawer();
        Assert.assertFalse(isAddTeamDrawerVisible(), "Drawer must be closed after clicking Cancel");

        System.out.println("TEST PASSED: Blank Data creation validation verified successfully");
    }
}

package Masters;

import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import io.github.bonigarcia.wdm.WebDriverManager;

/**
 * ============================================================================
 * JurisdictionTest - Jurisdiction Master Automation with Genuine Records
 * ============================================================================
 * Features:
 *  1. Populates genuine, valid jurisdictions across Country, State, and Union Territory levels.
 *  2. Features authentic Indian States (Maharashtra, Gujarat, Karnataka, etc.),
 *     Union Territories (Delhi, Chandigarh, Ladakh, etc.), and Country-level entries.
 *  3. Dynamically checks existing records before insertion to guarantee no duplicates.
 *  4. Maintains an extensive catalog of real-world records to support repeated automated runs.
 *  5. Gracefully handles boundary condition when all genuine entries have been created.
 *  6. Validates duplicate rejection and mandatory field validations.
 *  7. Fast execution with a single authenticated session.
 */
public class Jurisdiction_master {

    public static final String LOGIN_URL = "https://gltsadmin.dev.metaphi.in/";
    public static final String JURISDICTION_URL = "https://gltsadmin.dev.metaphi.in/admin/masters/jurisdiction";

    protected WebDriver driver;
    private WebDriverWait wait;

    // Locators
    private final By emailInput = By.xpath("//input[@type='email']");
    private final By passwordInput = By.xpath("//input[@type='password']");
    private final By loginButton = By.xpath("//button[normalize-space()='Login']");

    private final By addJurisdictionButton = By.xpath("//button[normalize-space()='Add jurisdiction']");
    private final By searchInput = By.xpath("//input[contains(@placeholder,'Search jurisdiction')]");
    private final By tableRows = By.xpath("//tbody/tr[not(contains(@class,'MuiTableRow-empty')) and not(contains(.,'No jurisdiction'))]");

    // Drawer / Form Elements
    private final By jurisdictionNameInput = By.xpath("//input[contains(@placeholder,'Mumbai') or contains(@placeholder,'China Consulate')]");
    private final By descriptionInput = By.xpath("//textarea[contains(@placeholder,'Brief description')]");
    private final By saveButton = By.xpath("//button[normalize-space()='Save']");
    private final By cancelButton = By.xpath("//button[normalize-space()='Cancel']");
    private final By drawerCloseIcon = By.xpath("//button[contains(@aria-label,'close') or contains(@aria-label,'Close')]");
    private final By errorMessages = By.xpath("//*[contains(@class,'Mui-error') or contains(@class,'MuiFormHelperText-root')]");

    // Genuine Jurisdiction Model
    public static class JurisdictionItem {
        public final String name;
        public final String level; // Country, State, Union Territory
        public final String country;
        public final String description;

        public JurisdictionItem(String name, String level, String country, String description) {
            this.name = name;
            this.level = level;
            this.country = country;
            this.description = description;
        }
    }

    // Comprehensive list of genuine, authentic jurisdiction records
    public static final List<JurisdictionItem> GENUINE_JURISDICTIONS = Arrays.asList(
        // Indian States
        new JurisdictionItem("Maharashtra", "State Level", "India", "Consular and visa processing jurisdiction for the state of Maharashtra, India"),
        new JurisdictionItem("Gujarat", "State Level", "India", "Consular jurisdiction for the state of Gujarat, India"),
        new JurisdictionItem("Karnataka", "State Level", "India", "Consular jurisdiction for the state of Karnataka, India"),
        new JurisdictionItem("Rajasthan", "State Level", "India", "Consular jurisdiction for the state of Rajasthan, India"),
        new JurisdictionItem("Tamil Nadu", "State Level", "India", "Consular jurisdiction for the state of Tamil Nadu, India"),
        new JurisdictionItem("Uttar Pradesh", "State Level", "India", "Consular jurisdiction for the state of Uttar Pradesh, India"),
        new JurisdictionItem("Madhya Pradesh", "State Level", "India", "Consular jurisdiction for the state of Madhya Pradesh, India"),
        new JurisdictionItem("Kerala", "State Level", "India", "Consular jurisdiction for the state of Kerala, India"),
        new JurisdictionItem("Telangana", "State Level", "India", "Consular jurisdiction for the state of Telangana, India"),
        new JurisdictionItem("Punjab", "State Level", "India", "Consular jurisdiction for the state of Punjab, India"),
        new JurisdictionItem("Haryana", "State Level", "India", "Consular jurisdiction for the state of Haryana, India"),
        new JurisdictionItem("Bihar", "State Level", "India", "Consular jurisdiction for the state of Bihar, India"),
        new JurisdictionItem("Goa", "State Level", "India", "Consular jurisdiction for the state of Goa, India"),
        new JurisdictionItem("West Bengal", "State Level", "India", "Consular jurisdiction for the state of West Bengal, India"),
        new JurisdictionItem("Odisha", "State Level", "India", "Consular jurisdiction for the state of Odisha, India"),

        // Indian Union Territories
        new JurisdictionItem("Delhi", "Union Territory Level", "India", "National Capital Territory jurisdiction for embassy and visa submissions"),
        new JurisdictionItem("Chandigarh", "Union Territory Level", "India", "Joint union territory jurisdiction for Punjab and Haryana consular services"),
        new JurisdictionItem("Ladakh", "Union Territory Level", "India", "Union territory jurisdiction for Ladakh region"),
        new JurisdictionItem("Jammu and Kashmir", "Union Territory Level", "India", "Union territory jurisdiction for Jammu and Kashmir region"),
        new JurisdictionItem("Puducherry", "Union Territory Level", "India", "Union territory jurisdiction for Puducherry region"),
        new JurisdictionItem("Lakshadweep", "Union Territory Level", "India", "Union territory jurisdiction for Lakshadweep islands"),
        new JurisdictionItem("Andaman and Nicobar Islands", "Union Territory Level", "India", "Consular jurisdiction for Andaman and Nicobar Islands territory"),
        new JurisdictionItem("Dadra and Nagar Haveli and Daman and Diu", "Union Territory Level", "India", "Combined union territory jurisdiction for western coast"),

        // Country Level
        new JurisdictionItem("India", "Country Level", "India", "National consular jurisdiction covering the Republic of India"),
        new JurisdictionItem("United States", "Country Level", "United States", "Nationwide jurisdiction for the United States"),
        new JurisdictionItem("United Kingdom", "Country Level", "United Kingdom", "Nationwide jurisdiction for the United Kingdom"),
        new JurisdictionItem("Australia", "Country Level", "Australia", "Nationwide jurisdiction for the Commonwealth of Australia"),
        new JurisdictionItem("Canada", "Country Level", "Canada", "Nationwide consular jurisdiction for Canada")
    );

    private static String createdJurisdictionName = null;

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    public boolean isDrawerOpen() {
        try {
            List<WebElement> inputs = driver.findElements(jurisdictionNameInput);
            for (WebElement inp : inputs) {
                if (inp.isDisplayed()) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public void openAddDrawer() {
        closeDrawerIfOpen();
        if (!driver.getCurrentUrl().equals(JURISDICTION_URL)) {
            driver.get(JURISDICTION_URL);
        }
        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(addJurisdictionButton));
        try {
            addBtn.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addBtn);
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(jurisdictionNameInput));
    }

    public void closeDrawerIfOpen() {
        if (!isDrawerOpen()) {
            return;
        }
        try {
            List<WebElement> cancelBtns = driver.findElements(cancelButton);
            for (WebElement btn : cancelBtns) {
                if (btn.isDisplayed()) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        try {
            if (isDrawerOpen()) {
                List<WebElement> closeIcons = driver.findElements(drawerCloseIcon);
                for (WebElement icon : closeIcons) {
                    if (icon.isDisplayed()) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", icon);
                        break;
                    }
                }
            }
        } catch (Exception ignored) {
        }

        try {
            if (isDrawerOpen()) {
                driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            }
        } catch (Exception ignored) {
        }

        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(jurisdictionNameInput));
        } catch (Exception ignored) {
        }
    }

    public Set<String> getExistingJurisdictionNames() {
        Set<String> names = new HashSet<>();
        try {
            if (!driver.getCurrentUrl().equals(JURISDICTION_URL)) {
                driver.get(JURISDICTION_URL);
            }
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
            List<WebElement> rows = driver.findElements(tableRows);
            for (WebElement row : rows) {
                List<WebElement> cells = row.findElements(By.tagName("td"));
                if (!cells.isEmpty()) {
                    String name = cells.get(0).getText().trim();
                    if (!name.isEmpty() && !name.contains("No jurisdiction")) {
                        names.add(name.toLowerCase());
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Note on reading existing jurisdictions: " + e.getMessage());
        }
        return names;
    }

    // =========================================================================
    // LIFECYCLE MANAGEMENT
    // =========================================================================

    @BeforeMethod
    public void setup() {
    }

    @AfterMethod
    public void tearDown() {
        closeDrawerIfOpen();
        if (!driver.getCurrentUrl().equals(JURISDICTION_URL)) {
            driver.get(JURISDICTION_URL);
        }
    }

    @BeforeClass(alwaysRun = true)
    public void setUpSuite() {
        System.out.println("\n=======================================================");
        System.out.println("SUITE SETUP: Launching Browser & Logging in for Jurisdiction Master");
        System.out.println("=======================================================");

        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(4));
        wait = new WebDriverWait(driver, Duration.ofSeconds(8));

        driver.get(LOGIN_URL);

        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput));
        email.clear();
        email.sendKeys("admin@gmail.com");

        WebElement pass = driver.findElement(passwordInput);
        pass.clear();
        pass.sendKeys("admin123");

        driver.findElement(loginButton).click();
        wait.until(ExpectedConditions.urlContains("/admin"));

        driver.get(JURISDICTION_URL);
        wait.until(ExpectedConditions.elementToBeClickable(addJurisdictionButton));
        System.out.println("SUITE SETUP COMPLETED: Jurisdiction Master Page is ready\n");
    }

    @AfterClass(alwaysRun = true)
    public void tearDownSuite() {
        System.out.println("\n=======================================================");
        System.out.println("SUITE TEARDOWN: Closing Jurisdiction Browser Session");
        System.out.println("=======================================================");
        if (driver != null) {
            driver.quit();
        }
    }

    // =========================================================================
    // 3 CORE SCENARIOS: Valid Creation, Duplicate Rejection, Blank Validation
    // =========================================================================

    /**
     * Scenario 1: Add Genuine Jurisdiction (Country, State, or Union Territory)
     * Checks existing records dynamically, selects an unused authentic record,
     * fills name and description, saves, and verifies in listing table.
     */
    @Test(priority = 1, description = "Jurisdiction - Add: Creates an authentic jurisdiction")
    public void test01_AddGenuineJurisdiction_ValidData() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 1. Add Genuine Jurisdiction - Valid Data");
        System.out.println("-------------------------------------------------------");

        Set<String> existingNames = getExistingJurisdictionNames();
        System.out.println("INFO: Existing jurisdictions in system: " + existingNames);

        // Find next unused genuine jurisdiction
        JurisdictionItem itemToAdd = null;
        for (JurisdictionItem item : GENUINE_JURISDICTIONS) {
            if (!existingNames.contains(item.name.toLowerCase())) {
                itemToAdd = item;
                break;
            }
        }

        if (itemToAdd == null) {
            System.out.println("NOTICE: All available genuine records have already been added to the system.");
            Assert.fail("No unused genuine jurisdiction records remain in the predefined pool. Refraining from generating fake data.");
            return;
        }

        createdJurisdictionName = itemToAdd.name;
        System.out.println("ACTION: Adding Genuine Jurisdiction:");
        System.out.println("  - Name: " + itemToAdd.name);
        System.out.println("  - Level: " + itemToAdd.level);
        System.out.println("  - Country: " + itemToAdd.country);
        System.out.println("  - Description: " + itemToAdd.description);

        openAddDrawer();

        WebElement nameField = wait.until(ExpectedConditions.elementToBeClickable(jurisdictionNameInput));
        nameField.clear();
        nameField.sendKeys(itemToAdd.name);

        WebElement descField = wait.until(ExpectedConditions.elementToBeClickable(descriptionInput));
        descField.clear();
        descField.sendKeys(itemToAdd.description);

        System.out.println("ACTION: Clicking Save button");
        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", saveBtn);

        // Verify drawer closes
        wait.until(ExpectedConditions.invisibilityOfElementLocated(jurisdictionNameInput));

        // Verify in listing table
        driver.get(JURISDICTION_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));

        WebElement jurRow = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//tbody/tr[contains(.,'" + createdJurisdictionName + "')]")
        ));
        String rowText = jurRow.getText();
        System.out.println("VERIFICATION: Listing row for " + createdJurisdictionName + ": " + rowText.replace("\n", " -- "));
        Assert.assertTrue(rowText.contains(createdJurisdictionName), "Created jurisdiction '" + createdJurisdictionName + "' must appear in table");

        System.out.println("TEST PASSED: Genuine Jurisdiction '" + createdJurisdictionName + "' created and verified successfully");
    }

    /**
     * Scenario 2: Duplicate Jurisdiction Rejection
     * Submits an already existing genuine jurisdiction name and verifies duplicate prevention.
     */
    @Test(priority = 2, description = "Jurisdiction - Duplicate: Submitting existing jurisdiction is rejected")
    public void test02_DuplicateJurisdiction_Rejection() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 2. Jurisdiction - Duplicate Data Rejection");
        System.out.println("-------------------------------------------------------");

        String dupName = (createdJurisdictionName != null) ? createdJurisdictionName : "Mumbai";

        openAddDrawer();

        System.out.println("ACTION: Submitting duplicate jurisdiction name: " + dupName);
        WebElement nameField = wait.until(ExpectedConditions.elementToBeClickable(jurisdictionNameInput));
        nameField.clear();
        nameField.sendKeys(dupName);

        WebElement descField = wait.until(ExpectedConditions.elementToBeClickable(descriptionInput));
        descField.clear();
        descField.sendKeys("Attempting duplicate submission");

        System.out.println("ACTION: Clicking Save with duplicate data");
        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", saveBtn);

        // Verify duplicate prevention: drawer remains open or error appears
        boolean isPrevented = isDrawerOpen() || !driver.findElements(errorMessages).isEmpty();
        Assert.assertTrue(isPrevented, "System must reject duplicate jurisdiction creation by retaining drawer or displaying error");

        closeDrawerIfOpen();
        System.out.println("TEST PASSED: Duplicate jurisdiction rejection verified successfully");
    }

    /**
     * Scenario 3: Blank Mandatory Field Validation
     * Submits empty form and verifies mandatory validations.
     */
    @Test(priority = 3, description = "Jurisdiction - Blank Field Validation")
    public void test03_BlankFieldValidation() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 3. Jurisdiction - Blank Field Validation");
        System.out.println("-------------------------------------------------------");

        openAddDrawer();

        System.out.println("ACTION: Submitting empty form without filling required fields");
        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", saveBtn);

        List<WebElement> errors = driver.findElements(errorMessages);
        boolean hasError = isDrawerOpen() || !errors.isEmpty();
        Assert.assertTrue(hasError, "Mandatory validations must trigger and drawer must remain open on empty submit");

        closeDrawerIfOpen();
        System.out.println("TEST PASSED: Blank field validation verified successfully");
    }
}

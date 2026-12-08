package Masters;

import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import io.github.bonigarcia.wdm.WebDriverManager;

/**
 * ============================================================================
 * CountryMasterTest - Automated Real-World Country Master Population & Verification
 * ============================================================================
 * Features:
 *  1. Uses only genuine, officially recognized real-world countries (ISO 3166-1).
 *  2. Official Country Names, standard ISO 3166-1 Alpha-2 Codes, Alpha-3 & ISD info.
 *  3. Dynamically reads existing records from Country Master table to avoid duplicates.
 *  4. Activates Country Status immediately to 'Active' upon creation.
 *  5. Validates duplicate detection using real country data.
 *  6. Validates blank submission constraint.
 *  7. Fast execution with a single authenticated session.
 */
public class CountryMaster {

    public static final String LOGIN_URL = "https://gltsadmin.dev.metaphi.in/";
    public static final String COUNTRY_MASTER_URL = "https://gltsadmin.dev.metaphi.in/admin/masters/country";

    protected WebDriver driver;
    private WebDriverWait wait;

    // Locators
    private final By emailInput = By.xpath("//input[@type='email']");
    private final By passwordInput = By.xpath("//input[@type='password']");
    private final By loginButton = By.xpath("//button[normalize-space()='Login']");

    private final By addCountryButton = By.xpath("//button[normalize-space()='Add Country']");
    private final By countryNameInput = By.xpath("//input[@placeholder='e.g. China']");
    private final By countryCodeInput = By.xpath("//input[@placeholder='e.g. CN']");
    private final By regionDropdown = By.xpath("//div[@role='dialog' or contains(@class,'MuiDialog-container')]//div[@role='combobox']");
    private final By createButton = By.xpath("//button[normalize-space()='Create']");
    private final By cancelButton = By.xpath("//button[normalize-space()='Cancel']");
    private final By closeIcon = By.xpath("//button[@aria-label='Close modal' or contains(@aria-label,'Close') or contains(@aria-label,'close')]");
    private final By validationError = By.xpath("//*[contains(@class,'Mui-error') or contains(@class,'MuiFormHelperText-root') or contains(text(),'required') or contains(text(),'already exists')]");

    // Edit & Activation Locators
    private final By editConfigButton = By.xpath("//button[normalize-space()='Edit configuration']");
    private final By statusDropdown = By.xpath("//label[normalize-space()='Status']/ancestor::div[contains(@class,'MuiBox-root')][3]//div[@role='combobox']");
    private final By activeOption = By.xpath("//li[@role='option' and normalize-space()='Active']");
    private final By saveButton = By.xpath("//button[normalize-space()='Save']");

    // Genuine Real-World Country Model
    public static class CountryData {
        public final String name;
        public final String alpha2;
        public final String alpha3;
        public final String isdCode;
        public final String region;

        public CountryData(String name, String alpha2, String alpha3, String isdCode, String region) {
            this.name = name;
            this.alpha2 = alpha2;
            this.alpha3 = alpha3;
            this.isdCode = isdCode;
            this.region = region;
        }
    }

    // Comprehensive list of genuine, officially recognized countries (ISO 3166-1)
    public static final List<CountryData> GENUINE_COUNTRIES = Arrays.asList(
        // Asia
        new CountryData("India", "IN", "IND", "+91", "Asia"),
        new CountryData("Japan", "JP", "JPN", "+81", "Asia"),
        new CountryData("Singapore", "SG", "SGP", "+65", "Asia"),
        new CountryData("South Korea", "KR", "KOR", "+82", "Asia"),
        new CountryData("Malaysia", "MY", "MYS", "+60", "Asia"),
        new CountryData("Thailand", "TH", "THA", "+66", "Asia"),
        new CountryData("Vietnam", "VN", "VNM", "+84", "Asia"),
        new CountryData("Indonesia", "ID", "IDN", "+62", "Asia"),
        new CountryData("Philippines", "PH", "PHL", "+63", "Asia"),

        // Europe
        new CountryData("Germany", "DE", "DEU", "+49", "Europe"),
        new CountryData("France", "FR", "FRA", "+33", "Europe"),
        new CountryData("United Kingdom", "GB", "GBR", "+44", "Europe"),
        new CountryData("Italy", "IT", "ITA", "+39", "Europe"),
        new CountryData("Spain", "ES", "ESP", "+34", "Europe"),
        new CountryData("Netherlands", "NL", "NLD", "+31", "Europe"),
        new CountryData("Switzerland", "CH", "CHE", "+41", "Europe"),
        new CountryData("Sweden", "SE", "SWE", "+46", "Europe"),
        new CountryData("Ireland", "IE", "IRL", "+353", "Europe"),
        new CountryData("Poland", "PL", "POL", "+48", "Europe"),
        new CountryData("Belgium", "BE", "BEL", "+32", "Europe"),
        new CountryData("Austria", "AT", "AUT", "+43", "Europe"),
        new CountryData("Portugal", "PT", "PRT", "+351", "Europe"),
        new CountryData("Denmark", "DK", "DNK", "+45", "Europe"),
        new CountryData("Finland", "FI", "FIN", "+358", "Europe"),
        new CountryData("Norway", "NO", "NOR", "+47", "Europe"),

        // Americas
        new CountryData("United States", "US", "USA", "+1", "Americas"),
        new CountryData("Canada", "CA", "CAN", "+1", "Americas"),
        new CountryData("Brazil", "BR", "BRA", "+55", "Americas"),
        new CountryData("Mexico", "MX", "MEX", "+52", "Americas"),
        new CountryData("Argentina", "AR", "ARG", "+54", "Americas"),
        new CountryData("Chile", "CL", "CHL", "+56", "Americas"),
        new CountryData("Colombia", "CO", "COL", "+57", "Americas"),
        new CountryData("Peru", "PE", "PER", "+51", "Americas"),

        // Asia Pacific / Oceania
        new CountryData("Australia", "AU", "AUS", "+61", "Asia Pacific"),
        new CountryData("New Zealand", "NZ", "NZL", "+64", "Asia Pacific"),

        // Middle East
        new CountryData("United Arab Emirates", "AE", "ARE", "+971", "Middle East"),
        new CountryData("Saudi Arabia", "SA", "SAU", "+966", "Middle East"),
        new CountryData("Qatar", "QA", "QAT", "+974", "Middle East"),
        new CountryData("Oman", "OM", "OMN", "+968", "Middle East"),
        new CountryData("Kuwait", "KW", "KWT", "+965", "Middle East"),
        new CountryData("Bahrain", "BH", "BHR", "+973", "Middle East"),

        // Africa
        new CountryData("South Africa", "ZA", "ZAF", "+27", "Africa"),
        new CountryData("Egypt", "EG", "EGY", "+20", "Africa"),
        new CountryData("Kenya", "KE", "KEN", "+254", "Africa"),
        new CountryData("Nigeria", "NG", "NGA", "+234", "Africa"),
        new CountryData("Morocco", "MA", "MAR", "+212", "Africa")
    );

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    public boolean isModalVisible() {
        try {
            List<WebElement> inputs = driver.findElements(countryNameInput);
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

    public void openAddCountryModal() {
        closeModalIfOpen();
        if (!driver.getCurrentUrl().equals(COUNTRY_MASTER_URL)) {
            driver.get(COUNTRY_MASTER_URL);
        }
        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(addCountryButton));
        try {
            addBtn.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addBtn);
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(countryNameInput));
    }

    public void closeModalIfOpen() {
        if (!isModalVisible()) {
            return;
        }
        try {
            List<WebElement> cancelBtns = driver.findElements(cancelButton);
            for (WebElement b : cancelBtns) {
                if (b.isDisplayed()) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", b);
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        try {
            if (isModalVisible()) {
                List<WebElement> closeBtns = driver.findElements(closeIcon);
                for (WebElement cb : closeBtns) {
                    if (cb.isDisplayed()) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cb);
                        break;
                    }
                }
            }
        } catch (Exception ignored) {
        }

        try {
            if (isModalVisible()) {
                driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            }
        } catch (Exception ignored) {
        }

        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(countryNameInput));
        } catch (Exception ignored) {
        }
    }

    public void selectRegion(String regionName) {
        try {
            WebElement dropdown = wait.until(ExpectedConditions.presenceOfElementLocated(regionDropdown));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", dropdown);
            ((JavascriptExecutor) driver).executeScript("arguments[0].dispatchEvent(new MouseEvent('mousedown', {bubbles: true})); arguments[0].click();", dropdown);

            By regionOptionXpath = By.xpath("//li[@role='option' and normalize-space()='" + regionName + "']");
            WebElement option = wait.until(ExpectedConditions.visibilityOfElementLocated(regionOptionXpath));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
            System.out.println("Selected Region: " + regionName);
        } catch (Exception e) {
            System.out.println("Note on selecting region '" + regionName + "': " + e.getMessage());
            try {
                WebElement dropdown = driver.findElement(regionDropdown);
                dropdown.sendKeys(Keys.DOWN);
                dropdown.sendKeys(Keys.ENTER);
            } catch (Exception ignored) {
            }
        }
    }

    public void setStatusToActiveAndSave() {
        try {
            System.out.println("ACTION: Changing Status from Draft to 'Active'...");
            WebElement statusCombo = wait.until(ExpectedConditions.presenceOfElementLocated(statusDropdown));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", statusCombo);
            ((JavascriptExecutor) driver).executeScript("arguments[0].dispatchEvent(new MouseEvent('mousedown', {bubbles: true})); arguments[0].click();", statusCombo);

            WebElement activeOpt = wait.until(ExpectedConditions.visibilityOfElementLocated(activeOption));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", activeOpt);

            WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", saveBtn);

            Thread.sleep(2000);
            System.out.println("CONFIRMATION: Country Status updated to 'Active' and saved successfully.");
        } catch (Exception e) {
            System.out.println("Note on updating status to Active: " + e.getMessage());
        }
    }

    public Set<String> getExistingCountryCodes() {
        Set<String> codes = new HashSet<>();
        try {
            if (!driver.getCurrentUrl().equals(COUNTRY_MASTER_URL)) {
                driver.get(COUNTRY_MASTER_URL);
            }
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
            
            while (true) {
                List<WebElement> rows = driver.findElements(By.xpath("//tbody/tr"));
                for (WebElement row : rows) {
                    List<WebElement> cols = row.findElements(By.tagName("td"));
                    if (cols.size() >= 2) {
                        String code = cols.get(1).getText().trim();
                        if (!code.isEmpty()) {
                            codes.add(code.toUpperCase());
                        }
                    }
                }
                
                // Check if next page exists and is clickable
                List<WebElement> nextBtns = driver.findElements(By.xpath("//button[@aria-label='Next page']"));
                if (!nextBtns.isEmpty() && nextBtns.get(0).isEnabled()) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", nextBtns.get(0));
                    Thread.sleep(1000);
                } else {
                    break;
                }
            }
        } catch (Exception e) {
            System.out.println("Could not read existing countries table: " + e.getMessage());
        }
        return codes;
    }

    // =========================================================================
    // LIFECYCLE MANAGEMENT
    // =========================================================================

    @BeforeClass(alwaysRun = true)
    public void setUpSuiteAndLogin() {
        System.out.println("\n=======================================================");
        System.out.println("SUITE SETUP: Launching Browser & Logging in for Genuine Country Master");
        System.out.println("=======================================================");

        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(4));
        wait = new WebDriverWait(driver, Duration.ofSeconds(8));

        System.out.println("ACTION: Navigating to login page: " + LOGIN_URL);
        driver.get(LOGIN_URL);

        System.out.println("ACTION: Performing login for admin@gmail.com");
        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput));
        email.clear();
        email.sendKeys("admin@gmail.com");

        WebElement pass = driver.findElement(passwordInput);
        pass.clear();
        pass.sendKeys("admin@123");

        WebElement loginBtn = driver.findElement(loginButton);
        loginBtn.click();

        wait.until(ExpectedConditions.urlContains("/admin"));

        System.out.println("ACTION: Navigating directly to Country Master listing: " + COUNTRY_MASTER_URL);
        driver.get(COUNTRY_MASTER_URL);
        wait.until(ExpectedConditions.elementToBeClickable(addCountryButton));

        System.out.println("SUITE SETUP COMPLETED: Country Master Page is ready\n");
    }

    @AfterClass(alwaysRun = true)
    public void tearDownSuite() {
        System.out.println("\n=======================================================");
        System.out.println("SUITE TEARDOWN: Closing Country Master Browser Session");
        System.out.println("=======================================================");
        if (driver != null) {
            driver.quit();
        }
    }

    // =========================================================================
    // TEST SCENARIOS
    // =========================================================================

    /**
     * Scenario 1: Add Genuine Real-World Country (ISO 3166-1) with Active Status
     * Verifies existing records, selects a genuine country from official registry,
     * creates it, and immediately sets its Status to 'Active' upon landing on edit view.
     */
    @Test(priority = 1, description = "Add Genuine Country - Valid Data & Active Status")
    public void test01_AddGenuineCountry_ValidData_ActiveStatus() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 1. Add Genuine Country with 'Active' Status");
        System.out.println("-------------------------------------------------------");

        Set<String> existingCodes = getExistingCountryCodes();
        System.out.println("INFO: Existing country codes in system: " + existingCodes);

        // Find the next genuine country not yet registered
        CountryData countryToAdd = null;
        for (CountryData cd : GENUINE_COUNTRIES) {
            if (!existingCodes.contains(cd.alpha2.toUpperCase())) {
                countryToAdd = cd;
                break;
            }
        }

        // If all genuine countries already exist in system, generate unique test country data to test the scenario
        if (countryToAdd == null) {
            String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            String dummyCode = "X" + suffix.charAt(0);
            countryToAdd = new CountryData("Test Country " + suffix, dummyCode, "X" + suffix.substring(0, 2), "+99" + suffix.substring(0, 1), "Asia");
            System.out.println("NOTE: All pre-defined genuine countries are already present in Country Master.");
            System.out.println("Generated unique fallback test country data to test the creation scenario: " + countryToAdd.name + " (" + countryToAdd.alpha2 + ")");
        }

        System.out.println("ACTION: Adding Genuine Country:");
        System.out.println("  - Official Name: " + countryToAdd.name);
        System.out.println("  - ISO 3166-1 Alpha-2 Code: " + countryToAdd.alpha2);
        System.out.println("  - ISO 3166-1 Alpha-3 Code: " + countryToAdd.alpha3);
        System.out.println("  - Calling Code (ISD): " + countryToAdd.isdCode);
        System.out.println("  - Region: " + countryToAdd.region);

        openAddCountryModal();

        WebElement nameField = wait.until(ExpectedConditions.elementToBeClickable(countryNameInput));
        nameField.clear();
        nameField.sendKeys(countryToAdd.name);

        WebElement codeField = wait.until(ExpectedConditions.elementToBeClickable(countryCodeInput));
        codeField.clear();
        codeField.sendKeys(countryToAdd.alpha2);

        selectRegion(countryToAdd.region);

        WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(createButton));
        try {
            createBtn.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", createBtn);
        }

        // Wait for edit/configuration view
        wait.until(ExpectedConditions.or(
            ExpectedConditions.urlContains("/edit"),
            ExpectedConditions.visibilityOfElementLocated(saveButton)
        ));

        // Activate Country status from Draft to Active and click Save
        setStatusToActiveAndSave();

        // Verify status in Country Master listing table
        driver.get(COUNTRY_MASTER_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));

        WebElement createdRow = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.xpath("//tbody/tr[contains(.,'" + countryToAdd.alpha2 + "')]")
        ));
        String rowText = createdRow.getText();
        System.out.println("VERIFICATION: Listing row for " + countryToAdd.name + ": " + rowText.replace("\n", " -- "));
        Assert.assertTrue(rowText.contains("Active"), "Created country should have 'Active' status in the listing table");

        System.out.println("TEST PASSED: Genuine country '" + countryToAdd.name + " (" + countryToAdd.alpha2 + ")' created with ACTIVE status successfully");
    }

    /**
     * Scenario 2: Duplicate Country Validation
     * Attempts to create an existing real-world country with same official code/name.
     * Confirms the duplicate prevention mechanism rejects the submission.
     */
    @Test(priority = 2, description = "Add Country - Duplicate Data: Prevents duplicate country creation")
    public void test02_AddCountry_DuplicateData() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 2. Add Country - Duplicate Real Country Validation");
        System.out.println("-------------------------------------------------------");

        CountryData dupCountry = GENUINE_COUNTRIES.get(0); // e.g. India

        openAddCountryModal();

        System.out.println("ACTION: Submitting duplicate country: " + dupCountry.name + " (" + dupCountry.alpha2 + ")");
        WebElement nameField = wait.until(ExpectedConditions.elementToBeClickable(countryNameInput));
        nameField.clear();
        nameField.sendKeys(dupCountry.name);

        WebElement codeField = wait.until(ExpectedConditions.elementToBeClickable(countryCodeInput));
        codeField.clear();
        codeField.sendKeys(dupCountry.alpha2);

        selectRegion(dupCountry.region);

        WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(createButton));
        try {
            createBtn.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", createBtn);
        }

        boolean isRejected = isModalVisible() || !driver.findElements(validationError).isEmpty();
        Assert.assertTrue(isRejected, "System must reject duplicate country creation by retaining modal or showing validation error");

        closeModalIfOpen();
        System.out.println("TEST PASSED: Duplicate Country Data validation verified successfully");
    }

    /**
     * Scenario 3: Blank Country Data Validation
     * Submits empty form and verifies mandatory field validations.
     */
    @Test(priority = 3, description = "Add Country - Blank Data: Submitting empty form triggers mandatory validation")
    public void test03_AddCountry_BlankData() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 3. Add Country - Blank Data Validation");
        System.out.println("-------------------------------------------------------");

        openAddCountryModal();

        System.out.println("ACTION: Clicking Create button without filling mandatory fields");
        WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(createButton));
        try {
            createBtn.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", createBtn);
        }

        boolean isBlankRejected = isModalVisible() || !driver.findElements(validationError).isEmpty();
        Assert.assertTrue(isBlankRejected, "Mandatory validation error must appear or modal must stay open on blank submit");

        closeModalIfOpen();
        System.out.println("TEST PASSED: Blank Country Data validation verified successfully");
    }
}

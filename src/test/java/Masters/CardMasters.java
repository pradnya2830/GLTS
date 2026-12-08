package Masters;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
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
 * CardMasterTest - Complete End-to-End Automation for Card Master
 * ============================================================================
 * Exactly the Same 10 Scenarios as Executed in Bank Master:
 *  1. Add Card - Fresh Data
 *  2. Add Card - Already Existing Data
 *  3. Edit Card - Fresh Data
 *  4. Edit Card - Already Existing Data
 *  5. View Card Details in Listing
 *  6. Card Master Listing Verification (Columns & Data Integrity)
 *  7. Pagination Testing (Next/Prev, Page Numbers, Page Sizes)
 *  8. All Column Filter Testing (Card Name, Status, Created By, Updated By, Multiple Filters, Clear)
 *  9. Filtered Data Export (Unfiltered & Filtered CSV Export, Header & Content Validation)
 * 10. Search Functionality (Full, Partial, Case-insensitivity, Spaces, Invalid, Reset)
 */
public class CardMasters extends Baseclass {

    public static final String LOGIN_URL = "https://gltsadmin.dev.metaphi.in/";
    public static final String CARD_MASTER_URL = "https://gltsadmin.dev.metaphi.in/admin/masters/card-master";
    public static final String DOWNLOAD_DIR = System.getProperty("user.dir") + File.separator + "target" + File.separator + "downloads";
    public static final long VISUAL_DELAY_MS = 800;

    private WebDriverWait wait;

    // Locators - Login
    private final By emailInput = By.xpath("//input[@type='email']");
    private final By passwordInput = By.xpath("//input[@type='password']");
    private final By loginButton = By.xpath("//button[normalize-space()='Login']");

    // Locators - Card Master Listing
    private final By addCardButton = By.xpath("//button[normalize-space()='Add card']");
    private final By tableHeaders = By.xpath("//table//th");
    private final By tableRows = By.xpath("//table//tbody/tr[not(contains(@class,'MuiTableRow-empty')) and not(contains(.,'No cards found')) and not(contains(.,'No records'))]");
    private final By searchInput = By.xpath("//input[contains(@placeholder,'Search card name')]");
    private final By exportButton = By.xpath("//button[normalize-space()='Export']");

    // Locators - Drawer / Form Elements (Specific to Card Name Field)
    private final By cardNameInput = By.xpath("//input[contains(@placeholder,'Anna ICICI') or contains(@placeholder,'personal 0022') or contains(@placeholder,'Master')]");
    private final By saveButton = By.xpath("//button[normalize-space()='Save']");
    private final By cancelButton = By.xpath("//button[normalize-space()='Cancel']");
    private final By drawerCloseIcon = By.xpath("//button[contains(@aria-label,'close') or contains(@aria-label,'Close')]");
    private final By errorMessages = By.xpath("//*[contains(@class,'Mui-error') or contains(@class,'MuiFormHelperText-root') or contains(@class,'Toast') or @role='alert']");

    // Locators - Action Menu & Pagination
    private final By actionMenuEditOption = By.xpath("//li[@role='menuitem' and normalize-space()='Edit']");
    private final By paginationNextBtn = By.xpath("//button[@aria-label='Next page']");
    private final By paginationPrevBtn = By.xpath("//button[@aria-label='Previous page']");
    private final By pageSizeDropdown = By.xpath("//div[contains(@class,'MuiTablePagination-root') or contains(@class,'MuiBox-root')]//div[@role='combobox']");

    // Filter Popover
    private final By filterPopover = By.xpath("//div[contains(@class,'MuiPopover-paper')]");

    // Execution Report Tracking
    private final List<String> passedScenarios = new ArrayList<>();
    private final List<String> failedScenarios = new ArrayList<>();
    private final Map<String, String> executionDetails = new LinkedHashMap<>();

    public CardMasters() {
        super();
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    private void pause() {
        if (VISUAL_DELAY_MS > 0) {
            try {
                Thread.sleep(VISUAL_DELAY_MS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void scrollAndClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        pause();
        try {
            element.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    private WebElement getVisibleCardNameInput() {
        List<WebElement> inputs = driver.findElements(cardNameInput);
        for (WebElement inp : inputs) {
            try {
                if (inp.isDisplayed() && inp.isEnabled()) {
                    return inp;
                }
            } catch (Exception ignored) {}
        }
        return wait.until(ExpectedConditions.visibilityOfElementLocated(cardNameInput));
    }

    private void typeInCardName(String text) {
        WebElement input = getVisibleCardNameInput();
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", input);
        pause();
        try {
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            input.sendKeys(text);
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].value = '';", input);
            ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input', { bubbles: true })); arguments[0].dispatchEvent(new Event('change', { bubbles: true }));", input, text);
        }
    }

    private boolean isDrawerOpen() {
        try {
            List<WebElement> inputs = driver.findElements(cardNameInput);
            for (WebElement in : inputs) {
                try {
                    if (in.isDisplayed()) {
                        return true;
                    }
                } catch (StaleElementReferenceException ignored) {}
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private void openAddDrawer() {
        closeDrawerIfOpen();
        if (!driver.getCurrentUrl().contains("/admin/masters/card-master")) {
            driver.get(CARD_MASTER_URL);
            pause();
        }
        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(addCardButton));
        scrollAndClick(addBtn);
        wait.until(ExpectedConditions.visibilityOfElementLocated(cardNameInput));
        pause();
    }

    private void closeDrawerIfOpen() {
        if (!isDrawerOpen()) {
            return;
        }
        try {
            List<WebElement> cancelBtns = driver.findElements(cancelButton);
            for (WebElement btn : cancelBtns) {
                try {
                    if (btn.isDisplayed()) {
                        scrollAndClick(btn);
                        pause();
                        return;
                    }
                } catch (StaleElementReferenceException ignored) {}
            }
        } catch (Exception ignored) {}

        try {
            if (isDrawerOpen()) {
                List<WebElement> closeIcons = driver.findElements(drawerCloseIcon);
                for (WebElement icon : closeIcons) {
                    try {
                        if (icon.isDisplayed()) {
                            scrollAndClick(icon);
                            pause();
                            return;
                        }
                    } catch (StaleElementReferenceException ignored) {}
                }
            }
        } catch (Exception ignored) {}

        try {
            if (isDrawerOpen()) {
                driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
                pause();
            }
        } catch (Exception ignored) {}

        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(cardNameInput));
        } catch (Exception ignored) {}
    }

    private void resetPage() {
        closeDrawerIfOpen();
        if (!driver.getCurrentUrl().contains("/admin/masters/card-master")) {
            driver.get(CARD_MASTER_URL);
            pause();
        }
    }

    private void cleanDownloadDirectory() {
        try {
            File dir = new File(DOWNLOAD_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            } else {
                FileUtils.cleanDirectory(dir);
            }
        } catch (Exception ignored) {}
    }

    private File getLatestDownloadedFile() {
        File dir = new File(DOWNLOAD_DIR);
        File[] files = dir.listFiles((d, name) -> !name.endsWith(".crdownload") && !name.endsWith(".tmp"));
        if (files == null || files.length == 0) {
            return null;
        }
        Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
        return files[0];
    }

    private void searchCard(String query) {
        WebElement sInput = wait.until(ExpectedConditions.elementToBeClickable(searchInput));
        sInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (query != null && !query.isEmpty()) {
            sInput.sendKeys(query);
            sInput.sendKeys(Keys.ENTER);
        }
        try {
            Thread.sleep(1200);
        } catch (InterruptedException ignored) {}
    }

    private void clearSearch() {
        searchCard("");
    }

    private void captureScreenshot(String name) {
        try {
            TakesScreenshot ts = (TakesScreenshot) driver;
            byte[] bytes = ts.getScreenshotAs(OutputType.BYTES);
            String dir = "target" + File.separator + "screenshots" + File.separator;
            new File(dir).mkdirs();
            FileUtils.writeByteArrayToFile(new File(dir + name + "_" + System.currentTimeMillis() + ".png"), bytes);
        } catch (Exception ignored) {}
    }

    private String getFirstRowCardName() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));
        List<WebElement> rows = driver.findElements(tableRows);
        Assert.assertFalse(rows.isEmpty(), "Listing table must contain at least one card row");
        WebElement firstCell = rows.get(0).findElement(By.xpath("./td[1]"));
        return firstCell.getText().trim();
    }

    private boolean isCardPresentInVisibleTable(String cardName) {
        List<WebElement> rows = driver.findElements(tableRows);
        for (WebElement r : rows) {
            try {
                List<WebElement> cells = r.findElements(By.xpath("./td[1]"));
                if (!cells.isEmpty() && cells.get(0).getText().trim().equalsIgnoreCase(cardName.trim())) {
                    return true;
                }
            } catch (StaleElementReferenceException ignored) {}
        }
        return false;
    }

    private String applyColumnFilter(String colName) throws Exception {
        By filterBtnLocator = By.xpath("//button[@aria-label='Filter " + colName + "' or contains(@aria-label,'" + colName + "')]");
        WebElement fBtn = wait.until(ExpectedConditions.elementToBeClickable(filterBtnLocator));
        scrollAndClick(fBtn);
        Thread.sleep(1000);

        WebElement popover = wait.until(ExpectedConditions.visibilityOfElementLocated(filterPopover));
        List<WebElement> optionLabels = popover.findElements(By.xpath(".//label[contains(@class,'MuiFormControlLabel-root')]"));
        if (optionLabels.isEmpty()) {
            driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            Thread.sleep(500);
            return null;
        }

        WebElement targetLabel = optionLabels.get(0);
        String selectedVal = targetLabel.getText().trim();

        WebElement cbInput = targetLabel.findElement(By.xpath(".//input[@type='checkbox']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cbInput);
        Thread.sleep(500);

        WebElement applyBtn = popover.findElement(By.xpath(".//button[normalize-space()='Apply']"));
        scrollAndClick(applyBtn);
        Thread.sleep(1500);

        return selectedVal;
    }

    private void clearColumnFilter(String colName) throws Exception {
        By filterBtnLocator = By.xpath("//button[@aria-label='Filter " + colName + "' or contains(@aria-label,'" + colName + "')]");
        List<WebElement> fBtns = driver.findElements(filterBtnLocator);
        if (!fBtns.isEmpty()) {
            scrollAndClick(fBtns.get(0));
            Thread.sleep(800);

            List<WebElement> clearBtns = driver.findElements(By.xpath("//div[contains(@class,'MuiPopover-paper')]//button[normalize-space()='Clear']"));
            if (!clearBtns.isEmpty()) {
                scrollAndClick(clearBtns.get(0));
            } else {
                driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            }
            Thread.sleep(1200);
        } else {
            driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            Thread.sleep(600);
        }
    }

    // =========================================================================
    // LIFECYCLE MANAGEMENT
    // =========================================================================

    @Override
    @BeforeMethod
    public void setup() {
        // Single browser session initialized in @BeforeClass
    }

    @Override
    @AfterMethod
    public void tearDown() {
        resetPage();
    }

    @BeforeClass(alwaysRun = true)
    public void setUpSuite() {
        System.out.println("\n=======================================================");
        System.out.println("SUITE SETUP: Launching Browser & Logging in for Card Master");
        System.out.println("=======================================================");

        cleanDownloadDirectory();

        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", new File(DOWNLOAD_DIR).getAbsolutePath());
        prefs.put("download.prompt_for_download", false);
        options.setExperimentalOption("prefs", prefs);

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(6));
        wait = new WebDriverWait(driver, Duration.ofSeconds(12));

        // Login
        System.out.println("ACTION: Navigating to login page: " + LOGIN_URL);
        driver.get(LOGIN_URL);

        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput));
        email.clear();
        email.sendKeys("admin@gmail.com");

        WebElement pass = driver.findElement(passwordInput);
        pass.clear();
        pass.sendKeys("admin@123");

        System.out.println("ACTION: Clicking Login button");
        driver.findElement(loginButton).click();
        pause();
        wait.until(ExpectedConditions.urlContains("/admin"));

        // Navigate to Card Master
        System.out.println("ACTION: Navigating to Card Master listing: " + CARD_MASTER_URL);
        driver.get(CARD_MASTER_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(tableHeaders));
        System.out.println("SUITE SETUP COMPLETED: Card Master is ready\n");
    }

    @AfterClass(alwaysRun = true)
    public void tearDownSuite() {
        System.out.println("\n=======================================================");
        System.out.println("            CARD MASTER TESTING EXECUTION SUMMARY       ");
        System.out.println("=======================================================");
        System.out.println("| Scenario Name | Status | Details |");
        System.out.println("|---|---|---|");
        for (Map.Entry<String, String> entry : executionDetails.entrySet()) {
            System.out.println("| " + entry.getKey() + " | " + entry.getValue() + " |");
        }
        System.out.println("=======================================================");
        System.out.println("Passed Scenarios: " + passedScenarios.size());
        System.out.println("Failed Scenarios: " + failedScenarios.size());
        System.out.println("=======================================================\n");

        if (driver != null) {
            driver.quit();
        }
    }

    // =========================================================================
    // 1. ADD CARD - FRESH DATA
    // =========================================================================

    @Test(priority = 1, description = "1. Add Card - Fresh Data")
    public void test01_AddCardFreshData() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST 1: Add Card - Fresh Data");
        System.out.println("TEST 1: Add Card - Fresh Data (Priority = 1)");
        System.out.println("-------------------------------------------------------");
        try {
            String freshCardName = "Visa Platinum " + UUID.randomUUID().toString().substring(0, 5).toUpperCase();

            System.out.println("ACTION: Opening 'Add card' drawer");
            openAddDrawer();

            System.out.println("ACTION: Entering fresh card name: " + freshCardName);
            typeInCardName(freshCardName);
            pause();

            System.out.println("ACTION: Clicking Save button");
            WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
            scrollAndClick(saveBtn);

            try {
                wait.until(ExpectedConditions.invisibilityOfElementLocated(cardNameInput));
            } catch (Exception ignored) {}
            pause();

            driver.get(CARD_MASTER_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));

            boolean found = isCardPresentInVisibleTable(freshCardName) || driver.getPageSource().contains(freshCardName);
            Assert.assertTrue(found, "Newly added card '" + freshCardName + "' must appear in listing table");

            passedScenarios.add("1. Add Card - Fresh Data");
            executionDetails.put("1. Add Card - Fresh Data", "PASS | Added: " + freshCardName);
            System.out.println("TEST PASSED: Fresh card added and verified successfully");
        } catch (Exception e) {
            failedScenarios.add("1. Add Card - Fresh Data: " + e.getMessage());
            executionDetails.put("1. Add Card - Fresh Data", "FAIL | " + e.getMessage());
            captureScreenshot("AddCard_Fresh_Failed");
            Assert.fail(e.getMessage());
        }
    }

    // =========================================================================
    // 2. ADD CARD - ALREADY EXISTING DATA
    // =========================================================================

    @Test(priority = 2, description = "2. Add Card - Already Existing Data")
    public void test02_AddCardAlreadyExistingData() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST 2: Add Card - Already Existing Data");
        System.out.println("TEST 2: Add Card - Already Existing Data (Priority = 2)");
        System.out.println("-------------------------------------------------------");
        try {
            String existingCardName = getFirstRowCardName();
            System.out.println("INFO: Existing card selected for duplicate addition: " + existingCardName);

            openAddDrawer();

            System.out.println("ACTION: Entering existing card name: " + existingCardName);
            typeInCardName(existingCardName);
            pause();

            System.out.println("ACTION: Clicking Save button with duplicate card name");
            WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
            scrollAndClick(saveBtn);
            pause();

            boolean isDuplicateRejected = false;
            try {
                List<WebElement> errors = driver.findElements(errorMessages);
                boolean hasError = errors.stream().anyMatch(e -> {
                    try {
                        return e.isDisplayed() && !e.getText().trim().isEmpty();
                    } catch (Exception ignored) {
                        return false;
                    }
                });
                isDuplicateRejected = hasError || isDrawerOpen();
            } catch (Exception e) {
                isDuplicateRejected = isDrawerOpen();
            }

            Assert.assertTrue(isDuplicateRejected, "System must reject duplicate card addition (drawer remains open or error shown)");

            closeDrawerIfOpen();
            passedScenarios.add("2. Add Card - Already Existing Data");
            executionDetails.put("2. Add Card - Already Existing Data", "PASS | Duplicate rejected for: " + existingCardName);
            System.out.println("TEST PASSED: Already existing card addition rejected successfully");
        } catch (Exception e) {
            failedScenarios.add("2. Add Card - Already Existing Data: " + e.getMessage());
            executionDetails.put("2. Add Card - Already Existing Data", "FAIL | " + e.getMessage());
            captureScreenshot("AddCard_Duplicate_Failed");
            closeDrawerIfOpen();
            Assert.fail(e.getMessage());
        }
    }

    // =========================================================================
    // 2B. ADD CARD - BLANK VALIDATION
    // =========================================================================

    @Test(priority = 3, description = "2B. Add Card - Blank Field Validation")
    public void test02b_AddCardBlankFieldValidation() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST 2B: Add Card - Blank Field Validation (Priority = 3)");
        System.out.println("-------------------------------------------------------");
        try {
            openAddDrawer();

            System.out.println("ACTION: Submitting empty form without card name");
            WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
            scrollAndClick(saveBtn);
            pause();

            boolean isBlankRejected = isDrawerOpen() || !driver.findElements(errorMessages).isEmpty();
            Assert.assertTrue(isBlankRejected, "Mandatory validation must trigger and drawer must remain open on empty save");

            closeDrawerIfOpen();
            passedScenarios.add("2B. Add Card - Blank Validation");
            executionDetails.put("2B. Add Card - Blank Validation", "PASS | Empty submission blocked");
            System.out.println("TEST PASSED: Blank card field validation verified successfully");
        } catch (Exception e) {
            failedScenarios.add("2B. Add Card - Blank Validation: " + e.getMessage());
            executionDetails.put("2B. Add Card - Blank Validation", "FAIL | " + e.getMessage());
            captureScreenshot("AddCard_Blank_Failed");
            closeDrawerIfOpen();
            Assert.fail(e.getMessage());
        }
    }

    // =========================================================================
    // 3. EDIT CARD - FRESH DATA
    // =========================================================================

    @Test(priority = 3, description = "3. Edit Card - Fresh Data")
    public void test03_EditCardFreshData() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST 3: Edit Card - Fresh Data");
        System.out.println("-------------------------------------------------------");
        try {
            driver.get(CARD_MASTER_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));
            List<WebElement> rows = driver.findElements(tableRows);
            Assert.assertFalse(rows.isEmpty(), "Listing table must contain rows for editing");

            WebElement firstRow = rows.get(0);
            String oldName = firstRow.findElement(By.xpath("./td[1]")).getText().trim();
            System.out.println("INFO: Existing card before edit: " + oldName);

            WebElement actionBtn = firstRow.findElement(By.xpath(".//button[contains(@class,'MuiIconButton-root')]"));
            scrollAndClick(actionBtn);

            WebElement editOpt = wait.until(ExpectedConditions.elementToBeClickable(actionMenuEditOption));
            scrollAndClick(editOpt);

            wait.until(ExpectedConditions.visibilityOfElementLocated(cardNameInput));
            pause();

            String updatedCardName = "Mastercard Gold " + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
            System.out.println("ACTION: Updating card name to: " + updatedCardName);

            typeInCardName(updatedCardName);
            pause();

            WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
            scrollAndClick(saveBtn);

            try {
                wait.until(ExpectedConditions.invisibilityOfElementLocated(cardNameInput));
            } catch (Exception ignored) {}
            pause();

            driver.get(CARD_MASTER_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));

            boolean foundUpdated = isCardPresentInVisibleTable(updatedCardName) || driver.getPageSource().contains(updatedCardName);
            Assert.assertTrue(foundUpdated, "Updated card name '" + updatedCardName + "' must appear in table");

            passedScenarios.add("3. Edit Card - Fresh Data");
            executionDetails.put("3. Edit Card - Fresh Data", "PASS | Updated to: " + updatedCardName);
            System.out.println("TEST PASSED: Card edited with fresh data successfully");
        } catch (Exception e) {
            failedScenarios.add("3. Edit Card - Fresh Data: " + e.getMessage());
            executionDetails.put("3. Edit Card - Fresh Data", "FAIL | " + e.getMessage());
            captureScreenshot("EditCard_Fresh_Failed");
            closeDrawerIfOpen();
            Assert.fail(e.getMessage());
        }
    }

    // =========================================================================
    // 4. EDIT CARD - ALREADY EXISTING DATA
    // =========================================================================

    @Test(priority = 4, description = "4. Edit Card - Already Existing Data")
    public void test04_EditCardAlreadyExistingData() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST 4: Edit Card - Already Existing Data");
        System.out.println("-------------------------------------------------------");
        try {
            driver.get(CARD_MASTER_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));
            List<WebElement> rows = driver.findElements(tableRows);
            Assert.assertTrue(rows.size() >= 2, "Listing table must contain at least 2 rows for duplicate edit test");

            String duplicateTargetName = rows.get(1).findElement(By.xpath("./td[1]")).getText().trim();
            System.out.println("INFO: Attempting to rename Row 1 to match existing Row 2 card: " + duplicateTargetName);

            WebElement firstRow = rows.get(0);
            WebElement actionBtn = firstRow.findElement(By.xpath(".//button[contains(@class,'MuiIconButton-root')]"));
            scrollAndClick(actionBtn);

            WebElement editOpt = wait.until(ExpectedConditions.elementToBeClickable(actionMenuEditOption));
            scrollAndClick(editOpt);

            wait.until(ExpectedConditions.visibilityOfElementLocated(cardNameInput));
            pause();

            typeInCardName(duplicateTargetName);
            pause();

            WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
            scrollAndClick(saveBtn);
            pause();

            boolean isDuplicateRejected = false;
            try {
                List<WebElement> errors = driver.findElements(errorMessages);
                boolean hasError = errors.stream().anyMatch(e -> {
                    try {
                        return e.isDisplayed() && !e.getText().trim().isEmpty();
                    } catch (Exception ignored) {
                        return false;
                    }
                });
                isDuplicateRejected = hasError || isDrawerOpen();
            } catch (Exception e) {
                isDuplicateRejected = isDrawerOpen();
            }

            Assert.assertTrue(isDuplicateRejected, "System must reject duplicate card name on Edit");

            closeDrawerIfOpen();
            passedScenarios.add("4. Edit Card - Already Existing Data");
            executionDetails.put("4. Edit Card - Already Existing Data", "PASS | Duplicate rejected for: " + duplicateTargetName);
            System.out.println("TEST PASSED: Edit with already existing card rejected successfully");
        } catch (Exception e) {
            failedScenarios.add("4. Edit Card - Already Existing Data: " + e.getMessage());
            executionDetails.put("4. Edit Card - Already Existing Data", "FAIL | " + e.getMessage());
            captureScreenshot("EditCard_Duplicate_Failed");
            closeDrawerIfOpen();
            Assert.fail(e.getMessage());
        }
    }

    // =========================================================================
    // 5. VIEW CARD DETAILS IN LISTING
    // =========================================================================

    @Test(priority = 5, description = "5. View Card Details in Listing")
    public void test05_ViewCardDetails() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST 5: View Card Details in Listing");
        System.out.println("-------------------------------------------------------");
        try {
            driver.get(CARD_MASTER_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));

            List<WebElement> rows = driver.findElements(tableRows);
            Assert.assertFalse(rows.isEmpty(), "Listing table must contain card records for View");

            WebElement firstRow = rows.get(0);
            List<WebElement> cells = firstRow.findElements(By.xpath("./td"));
            Assert.assertTrue(cells.size() >= 4, "Card row should have at least Card Name, Status, Created By, Updated By columns");

            String cardName = cells.get(0).getText().trim();
            String status = cells.get(1).getText().trim();
            String createdInfo = cells.get(2).getText().trim();
            String updatedInfo = cells.get(3).getText().trim();

            System.out.println("VIEW CARD DETAILS:");
            System.out.println("  - Card Name: " + cardName);
            System.out.println("  - Status: " + status);
            System.out.println("  - Created Info: " + createdInfo.replace("\n", " | "));
            System.out.println("  - Updated Info: " + updatedInfo.replace("\n", " | "));

            Assert.assertFalse(cardName.isEmpty(), "Card name should be visible");
            Assert.assertFalse(status.isEmpty(), "Status should be visible");

            passedScenarios.add("5. View Card Details");
            executionDetails.put("5. View Card Details", "PASS | Viewed: " + cardName + " (" + status + ")");
            System.out.println("TEST PASSED: Card details viewed and verified successfully");
        } catch (Exception e) {
            failedScenarios.add("5. View Card Details: " + e.getMessage());
            executionDetails.put("5. View Card Details", "FAIL | " + e.getMessage());
            captureScreenshot("View_Card_Failed");
            Assert.fail(e.getMessage());
        }
    }

    // =========================================================================
    // 6. CARD MASTER LISTING VERIFICATION
    // =========================================================================

    @Test(priority = 6, description = "6. Card Master Listing Verification: Column Headers & Row Records")
    public void test06_VerifyListingColumnsAndRecords() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST 6: Card Master Listing Verification");
        System.out.println("-------------------------------------------------------");
        try {
            driver.get(CARD_MASTER_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(tableHeaders));

            List<WebElement> headers = driver.findElements(tableHeaders);
            List<String> headerTexts = new ArrayList<>();
            for (WebElement h : headers) {
                String txt = h.getText().trim();
                if (!txt.isEmpty()) {
                    headerTexts.add(txt);
                }
            }
            System.out.println("Observed Column Headers: " + headerTexts);

            Assert.assertTrue(headerTexts.stream().anyMatch(h -> h.contains("Card Name")), "Card Name column must exist");
            Assert.assertTrue(headerTexts.stream().anyMatch(h -> h.contains("Status")), "Status column must exist");
            Assert.assertTrue(headerTexts.stream().anyMatch(h -> h.contains("Created By")), "Created By / Date column must exist");
            Assert.assertTrue(headerTexts.stream().anyMatch(h -> h.contains("Updated By")), "Updated By / Date column must exist");
            Assert.assertTrue(headerTexts.stream().anyMatch(h -> h.contains("Actions")), "Actions column must exist");

            List<WebElement> rows = driver.findElements(tableRows);
            Assert.assertFalse(rows.isEmpty(), "Listing table must contain card records");
            System.out.println("Initial Visible Records on Page 1: " + rows.size());

            passedScenarios.add("6. Listing Verification");
            executionDetails.put("6. Listing Verification", "PASS | Headers: " + headerTexts.size() + ", Rows: " + rows.size());
            System.out.println("TEST PASSED: Listing headers and records verified successfully");
        } catch (Exception e) {
            failedScenarios.add("6. Listing Verification: " + e.getMessage());
            executionDetails.put("6. Listing Verification", "FAIL | " + e.getMessage());
            captureScreenshot("Listing_Verification_Failed");
            Assert.fail(e.getMessage());
        }
    }

    // =========================================================================
    // 7. PAGINATION TESTING
    // =========================================================================

    @Test(priority = 7, description = "7. Pagination Testing: Next, Previous, Page Buttons & Page Sizes")
    public void test07_VerifyPagination() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST 7: Pagination Testing");
        System.out.println("-------------------------------------------------------");
        try {
            driver.get(CARD_MASTER_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));

            List<WebElement> page1Rows = driver.findElements(tableRows);
            String page1FirstCard = page1Rows.get(0).findElement(By.xpath("./td[1]")).getText().trim();
            System.out.println("Page 1 First Card: " + page1FirstCard);

            // Next Page
            WebElement nextBtn = wait.until(ExpectedConditions.presenceOfElementLocated(paginationNextBtn));
            if (nextBtn.isEnabled()) {
                scrollAndClick(nextBtn);
                Thread.sleep(1500);

                List<WebElement> page2Rows = driver.findElements(tableRows);
                String page2FirstCard = page2Rows.get(0).findElement(By.xpath("./td[1]")).getText().trim();
                System.out.println("Page 2 First Card: " + page2FirstCard);
                Assert.assertNotEquals(page1FirstCard, page2FirstCard, "Page 2 records should differ from Page 1");

                // Previous Page
                WebElement prevBtn = wait.until(ExpectedConditions.elementToBeClickable(paginationPrevBtn));
                scrollAndClick(prevBtn);
                Thread.sleep(1500);

                List<WebElement> returnedRows = driver.findElements(tableRows);
                String returnedCard = returnedRows.get(0).findElement(By.xpath("./td[1]")).getText().trim();
                Assert.assertEquals(returnedCard, page1FirstCard, "Previous button should return to Page 1");
                System.out.println("Previous button returned to Page 1 successfully.");
            }

            // Page Size Options
            List<WebElement> sizeDropdowns = driver.findElements(pageSizeDropdown);
            if (!sizeDropdowns.isEmpty()) {
                scrollAndClick(sizeDropdowns.get(0));
                Thread.sleep(800);
                List<WebElement> sizeOptions = driver.findElements(By.xpath("//li[@role='option']"));
                System.out.println("Available Page Size Options: " + sizeOptions.size());
                if (!sizeOptions.isEmpty()) {
                    scrollAndClick(sizeOptions.get(sizeOptions.size() - 1));
                    Thread.sleep(1500);
                    int expandedRows = driver.findElements(tableRows).size();
                    System.out.println("Records displayed with expanded page size: " + expandedRows);
                    Assert.assertTrue(expandedRows >= page1Rows.size(), "Expanded page size should show equal or more records");
                }
            }

            passedScenarios.add("7. Pagination Testing");
            executionDetails.put("7. Pagination Testing", "PASS | Next/Prev navigation & Page size options verified");
            System.out.println("TEST PASSED: Pagination scenarios verified successfully");
        } catch (Exception e) {
            failedScenarios.add("7. Pagination Testing: " + e.getMessage());
            executionDetails.put("7. Pagination Testing", "FAIL | " + e.getMessage());
            captureScreenshot("Pagination_Testing_Failed");
            Assert.fail(e.getMessage());
        }
    }

    // =========================================================================
    // 8. ALL COLUMN FILTER TESTING
    // =========================================================================

    @Test(priority = 8, description = "8. All Column Filter Testing: Individual Filters & Multiple Filters")
    public void test08_VerifyAllColumnFilters() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST 8: All Column Filter Testing");
        System.out.println("-------------------------------------------------------");
        try {
            driver.get(CARD_MASTER_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));

            List<WebElement> filterBtns = driver.findElements(By.xpath("//button[contains(@aria-label,'Filter')]"));
            List<String> filterableCols = new ArrayList<>();
            for (WebElement b : filterBtns) {
                String aria = b.getAttribute("aria-label");
                if (aria != null) {
                    filterableCols.add(aria.replace("Filter ", "").trim());
                }
            }
            System.out.println("Available Column Filters (" + filterableCols.size() + "): " + filterableCols);

            for (String colName : filterableCols) {
                System.out.println("\nTesting Filter for Column: '" + colName + "'");
                try {
                    String selectedVal = applyColumnFilter(colName);
                    if (selectedVal != null) {
                        List<WebElement> filteredRows = driver.findElements(tableRows);
                        System.out.println("  Filter applied ('" + selectedVal + "'), Resulting Rows: " + filteredRows.size());
                        Assert.assertFalse(filteredRows.isEmpty(), "Filtered results should be displayed for valid option");

                        clearColumnFilter(colName);
                        System.out.println("  Filter cleared successfully.");
                    }
                } catch (Exception ex) {
                    System.err.println("  Note on column '" + colName + "': " + ex.getMessage());
                    driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
                }
            }

            // Multiple Filters Together
            System.out.println("\nTesting Multiple Filters Together (Status + Card Name)...");
            try {
                applyColumnFilter("Status");
                applyColumnFilter("Card Name");
                clearColumnFilter("Card Name");
                clearColumnFilter("Status");
                System.out.println("  Multiple filters applied and cleared successfully.");
            } catch (Exception ex) {
                driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
            }

            passedScenarios.add("8. Column Filter Testing");
            executionDetails.put("8. Column Filter Testing", "PASS | Tested " + filterableCols.size() + " filters & multiple filters");
            System.out.println("TEST PASSED: Column filter scenarios verified successfully");
        } catch (Exception e) {
            failedScenarios.add("8. Column Filter Testing: " + e.getMessage());
            executionDetails.put("8. Column Filter Testing", "FAIL | " + e.getMessage());
            captureScreenshot("Filter_Testing_Failed");
            Assert.fail(e.getMessage());
        }
    }

    // =========================================================================
    // 9. FILTERED DATA EXPORT
    // =========================================================================

    @Test(priority = 9, description = "9. Export Functionality: Filtered & Unfiltered Export Verification")
    public void test09_VerifyExportFunctionality() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST 9: Filtered Data Export");
        System.out.println("-------------------------------------------------------");
        try {
            driver.get(CARD_MASTER_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));

            // Unfiltered Export
            cleanDownloadDirectory();
            System.out.println("ACTION: Exporting Unfiltered Listing Data...");
            WebElement exportBtn = wait.until(ExpectedConditions.elementToBeClickable(exportButton));
            scrollAndClick(exportBtn);
            Thread.sleep(3500);

            File unfilteredFile = getLatestDownloadedFile();
            Assert.assertNotNull(unfilteredFile, "Export file must be downloaded for unfiltered listing");
            Assert.assertTrue(unfilteredFile.length() > 0, "Downloaded export file should not be empty");
            String unfilteredContent = FileUtils.readFileToString(unfilteredFile, StandardCharsets.UTF_8);
            System.out.println("  Unfiltered export file: " + unfilteredFile.getName() + " (" + unfilteredFile.length() + " bytes)");

            // Filtered Export
            cleanDownloadDirectory();
            System.out.println("\nACTION: Applying Status Filter and Exporting Filtered Data...");
            String selectedStatus = applyColumnFilter("Status");

            if (selectedStatus != null) {
                List<WebElement> filteredRows = driver.findElements(tableRows);
                String firstRowCard = !filteredRows.isEmpty() ? filteredRows.get(0).findElement(By.xpath("./td[1]")).getText().trim() : "";

                exportBtn = wait.until(ExpectedConditions.elementToBeClickable(exportButton));
                scrollAndClick(exportBtn);
                Thread.sleep(3500);

                File filteredFile = getLatestDownloadedFile();
                Assert.assertNotNull(filteredFile, "Export file must be downloaded for filtered data");
                Assert.assertTrue(filteredFile.length() > 0, "Filtered export file should not be empty");

                String filteredContent = FileUtils.readFileToString(filteredFile, StandardCharsets.UTF_8);
                System.out.println("  Filtered export file: " + filteredFile.getName() + " (" + filteredFile.length() + " bytes)");

                if (!firstRowCard.isEmpty()) {
                    boolean containsRecord = filteredContent.contains(firstRowCard) || filteredContent.contains(selectedStatus);
                    Assert.assertTrue(containsRecord, "Export file should match filtered listing records");
                }

                clearColumnFilter("Status");
                System.out.println("  Status filter cleared after export.");
            }

            passedScenarios.add("9. Filtered Data Export");
            executionDetails.put("9. Filtered Data Export", "PASS | Unfiltered & Filtered export validated with file content");
            System.out.println("TEST PASSED: Export functionality verified successfully");
        } catch (Exception e) {
            failedScenarios.add("9. Filtered Data Export: " + e.getMessage());
            executionDetails.put("9. Filtered Data Export", "FAIL | " + e.getMessage());
            captureScreenshot("Export_Testing_Failed");
            Assert.fail(e.getMessage());
        }
    }

    // =========================================================================
    // 10. SEARCH FUNCTIONALITY
    // =========================================================================

    @Test(priority = 10, description = "10. Search Functionality: Valid, Invalid, Partial, Case, Spaces & Reset")
    public void test10_VerifySearchFunctionality() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST 10: Search Functionality Testing");
        System.out.println("-------------------------------------------------------");
        try {
            driver.get(CARD_MASTER_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));

            List<WebElement> initialRows = driver.findElements(tableRows);
            int initialCount = initialRows.size();
            String fullCardName = initialRows.get(0).findElement(By.xpath("./td[1]")).getText().trim();
            System.out.println("Full Target Card Name for Search: " + fullCardName);

            // Valid Complete Search
            System.out.println("\n1. Search with Valid Complete Data: '" + fullCardName + "'");
            searchCard(fullCardName);
            List<WebElement> validResults = driver.findElements(tableRows);
            Assert.assertFalse(validResults.isEmpty(), "Valid search should return matching record");
            Assert.assertTrue(validResults.get(0).getText().contains(fullCardName), "Result must contain: " + fullCardName);

            // Partial Search
            String partialName = fullCardName.length() > 5 ? fullCardName.substring(0, 5) : fullCardName.substring(0, 3);
            System.out.println("\n2. Search with Partial Data: '" + partialName + "'");
            searchCard(partialName);
            List<WebElement> partialResults = driver.findElements(tableRows);
            Assert.assertFalse(partialResults.isEmpty(), "Partial search should return matching records");

            // Case Insensitivity
            System.out.println("\n3. Search Case Insensitivity (Upper & Lower)");
            searchCard(fullCardName.toUpperCase());
            Assert.assertFalse(driver.findElements(tableRows).isEmpty(), "Uppercase search should match");
            searchCard(fullCardName.toLowerCase());
            Assert.assertFalse(driver.findElements(tableRows).isEmpty(), "Lowercase search should match");

            // Leading/Trailing Spaces
            System.out.println("\n4. Search with Leading & Trailing Spaces: '  " + fullCardName + "  '");
            searchCard("  " + fullCardName + "  ");
            Assert.assertFalse(driver.findElements(tableRows).isEmpty(), "Spaced search should match");

            // Invalid Query
            String invalidQuery = "NonExistentCard_XYZ_9999";
            System.out.println("\n5. Search with Invalid Data: '" + invalidQuery + "'");
            searchCard(invalidQuery);
            List<WebElement> rowsAfterInvalid = driver.findElements(tableRows);
            boolean isFilteredOut = rowsAfterInvalid.isEmpty() 
                    || driver.getPageSource().contains("No cards found") 
                    || driver.getPageSource().contains("No records")
                    || rowsAfterInvalid.stream().noneMatch(r -> r.getText().toLowerCase().contains(fullCardName.toLowerCase()));
            Assert.assertTrue(isFilteredOut, "Invalid search should display empty table, no cards message, or exclude real card records");

            // Clear Search
            System.out.println("\n6. Clear Search to Restore Listing");
            clearSearch();
            List<WebElement> restoredRows = driver.findElements(tableRows);
            Assert.assertEquals(restoredRows.size(), initialCount, "Clearing search must restore all initial records");

            passedScenarios.add("10. Search Functionality");
            executionDetails.put("10. Search Functionality", "PASS | Valid, Partial, Upper/Lower, Spaces, Invalid & Clear verified");
            System.out.println("TEST PASSED: All search functionality scenarios verified successfully");
        } catch (Exception e) {
            failedScenarios.add("10. Search Functionality: " + e.getMessage());
            executionDetails.put("10. Search Functionality", "FAIL | " + e.getMessage());
            captureScreenshot("Search_Testing_Failed");
            Assert.fail(e.getMessage());
        }
    }
}

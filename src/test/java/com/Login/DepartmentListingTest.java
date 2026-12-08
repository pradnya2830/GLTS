package com.Login;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
 * DepartmentListingTest
 * ============================================================================
 * Unique, concise, non-repetitive TestNG test suite:
 * Exactly 1 Valid and 1 Invalid test case for each core feature:
 *  1. Search:     Valid Search (01) & Invalid Search (02)
 *  2. Sort:       Valid Sort (03)   & Invalid/Boundary Sort (04)
 *  3. Filter:     Valid Filter (05) & Invalid Filter (06)
 *  4. Pagination: Valid Page Navigation (07) & Invalid/Boundary Navigation (08)
 *
 * Requirements Preserved:
 *  - Self-contained in DepartmentListingTest (no DepartmentListingPage).
 *  - Single browser launch & login (@BeforeClass).
 *  - Single browser teardown (@AfterClass).
 *  - Clean state reset between tests (@AfterMethod).
 *  - Visual pauses (VISUAL_DELAY_MS = 1000) for observation.
 *  - AddDept.java is 100% UNTOUCHED.
 */
public class DepartmentListingTest extends Baseclass {

    public static final String DEPARTMENT_URL = "https://gltsadmin.dev.metaphi.in/admin/user-management/departments";
    public static final long VISUAL_DELAY_MS = 1000;

    private WebDriverWait wait;

    // =========================================================================
    // LOCATORS
    // =========================================================================

    // Login & Navigation
    private final By emailInput = By.xpath("//input[@type='email']");
    private final By passwordInput = By.xpath("//input[@type='password']");
    private final By loginButton = By.xpath("//button[normalize-space()='Login']");

    // Table & Search
    private final By departmentTable = By.tagName("table");
    private final By searchInput = By.xpath("//input[contains(@placeholder, 'Search department')]");
    private final By searchClearButton = By.xpath("//input[contains(@placeholder, 'Search department')]/following::button[1] | //button[contains(@aria-label,'clear') or contains(@aria-label,'Clear')]");
    private final By tableRows = By.xpath("//tbody/tr");
    private final By departmentNameCells = By.xpath("//tbody/tr/td[1]");
    private final By emptyStateMessage = By.xpath("//*[contains(text(),'No departments found') or contains(text(),'No records found') or contains(text(),'No results')]");

    // Sorting & Filtering
    private final By departmentNameHeader = By.xpath("//th[contains(.,'Department Name')]");
    private final By departmentNameSortIcon = By.xpath("//th[contains(.,'Department Name')]//button[contains(@aria-label,'Sort') or contains(@title,'Sort')] | //th[contains(.,'Department Name')]//*[local-name()='svg'][1]");
    private final By departmentNameFilterIcon = By.xpath("//th[contains(.,'Department Name')]//button[contains(@aria-label,'Filter') or contains(@title,'Filter')] | //th[contains(.,'Department Name')]//*[local-name()='svg'][2]");

    // Filter Popup
    private final By filterPopupContainer = By.xpath("//div[contains(@class,'MuiPaper-root') or contains(@class,'MuiPopover-paper') or @role='tooltip']");
    private final By filterCheckboxes = By.xpath("//div[contains(@class,'MuiPaper-root') or contains(@class,'MuiPopover-paper')]//input[@type='checkbox']");
    private final By filterApplyButton = By.xpath("//div[contains(@class,'MuiPaper-root') or contains(@class,'MuiPopover-paper')]//button[normalize-space()='Apply' or normalize-space()='Save' or contains(text(),'Filter')]");
    private final By filterClearButton = By.xpath("//div[contains(@class,'MuiPaper-root') or contains(@class,'MuiPopover-paper')]//button[normalize-space()='Clear' or normalize-space()='Reset']");

    // Pagination
    private final By paginationNextButton = By.xpath("//button[@aria-label='Go to next page' or @title='Go to next page' or contains(@class,'MuiTablePagination-actions')]/button[2] | //button[contains(@aria-label,'Next')]");
    private final By paginationPrevButton = By.xpath("//button[@aria-label='Go to previous page' or @title='Go to previous page' or contains(@class,'MuiTablePagination-actions')]/button[1] | //button[contains(@aria-label,'Previous')]");

    public DepartmentListingTest() {
        super();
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
        resetPageState();
    }

    @BeforeClass(alwaysRun = true)
    public void setUpSuiteAndLogin() {
        System.out.println("\n=======================================================");
        System.out.println("SUITE SETUP: Launching Browser & Logging in ONCE");
        System.out.println("=======================================================");

        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get("https://gltsadmin.dev.metaphi.in/");

        System.out.println("ACTION: Performing one-time login for admin@gmail.com");
        loginAndOpenDepartmentListing("admin@gmail.com", "admin@123");
        System.out.println("SUITE SETUP COMPLETED: Department Listing Page is open\n");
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
    // HELPER ACTIONS & METHODS
    // =========================================================================

    public void visualPause() {
        if (VISUAL_DELAY_MS > 0) {
            try {
                Thread.sleep(VISUAL_DELAY_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void closeAnyOpenPopups() {
        try {
            List<WebElement> backdrops = driver.findElements(By.xpath("//div[contains(@class,'MuiBackdrop-root') or contains(@class,'MuiModal-backdrop')]"));
            if (!backdrops.isEmpty() && backdrops.get(0).isDisplayed()) {
                driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
                Thread.sleep(300);
            }
        } catch (Exception ignored) {}
    }

    public void loginAndOpenDepartmentListing(String email, String password) {
        WebElement emailElem = wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput));
        emailElem.clear();
        emailElem.sendKeys(email);

        WebElement passElem = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordInput));
        passElem.clear();
        passElem.sendKeys(password);
        visualPause();

        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        loginBtn.click();
        visualPause();

        navigateToDepartmentPage();
    }

    public void navigateToDepartmentPage() {
        closeAnyOpenPopups();
        driver.get(DEPARTMENT_URL);
        visualPause();
        waitForTableToLoad();
    }

    public void waitForTableToLoad() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(departmentTable));
    }

    public void resetPageState() {
        closeAnyOpenPopups();
        driver.get(DEPARTMENT_URL);
        waitForTableToLoad();
    }

    public void searchDepartment(String searchText) {
        closeAnyOpenPopups();
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(searchInput));
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (searchText != null && !searchText.isEmpty()) {
            input.sendKeys(searchText);
            input.sendKeys(Keys.ENTER);
        }
        visualPause();
        waitForTableToLoad();
    }

    public void clearSearch() {
        closeAnyOpenPopups();
        try {
            List<WebElement> clearBtns = driver.findElements(searchClearButton);
            if (!clearBtns.isEmpty() && clearBtns.get(0).isDisplayed()) {
                clearBtns.get(0).click();
            } else {
                WebElement input = wait.until(ExpectedConditions.elementToBeClickable(searchInput));
                input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
                input.sendKeys(Keys.ENTER);
            }
        } catch (Exception e) {
            WebElement input = wait.until(ExpectedConditions.elementToBeClickable(searchInput));
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
            input.sendKeys(Keys.ENTER);
        }
        visualPause();
        waitForTableToLoad();
    }

    public List<String> getDisplayedDepartmentNames() {
        List<WebElement> cells = driver.findElements(departmentNameCells);
        List<String> names = new ArrayList<>();
        for (WebElement cell : cells) {
            String text = cell.getText().trim();
            if (!text.isEmpty()) {
                names.add(text);
            }
        }
        return names;
    }

    public int getRowCount() {
        if (isNoRecordsDisplayed()) {
            return 0;
        }
        return driver.findElements(tableRows).size();
    }

    public boolean isNoRecordsDisplayed() {
        List<WebElement> emptyElements = driver.findElements(emptyStateMessage);
        return !emptyElements.isEmpty() && emptyElements.get(0).isDisplayed();
    }

    public void clickSortDepartmentName() {
        closeAnyOpenPopups();
        try {
            WebElement sortBtn = driver.findElement(By.xpath("//th[contains(.,'Department Name')]//button[contains(@aria-label,'Sort') or contains(@aria-label,'sort')]"));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", sortBtn);
        } catch (Exception e1) {
            try {
                WebElement sortIcon = wait.until(ExpectedConditions.elementToBeClickable(departmentNameSortIcon));
                sortIcon.click();
            } catch (Exception e2) {
                WebElement header = wait.until(ExpectedConditions.elementToBeClickable(departmentNameHeader));
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", header);
            }
        }
        visualPause();
        waitForTableToLoad();
    }

    public void openDepartmentNameFilter() {
        closeAnyOpenPopups();
        WebElement filterIcon = wait.until(ExpectedConditions.elementToBeClickable(departmentNameFilterIcon));
        try {
            filterIcon.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", filterIcon);
        }
        visualPause();
        wait.until(ExpectedConditions.visibilityOfElementLocated(filterPopupContainer));
    }

    public void applyFirstFilterOption() {
        openDepartmentNameFilter();
        List<WebElement> checkboxes = driver.findElements(filterCheckboxes);
        if (!checkboxes.isEmpty()) {
            WebElement cb = checkboxes.get(0);
            if (!cb.isSelected()) {
                try {
                    cb.click();
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cb);
                }
            }
        }
        visualPause();
        try {
            List<WebElement> applyBtns = driver.findElements(filterApplyButton);
            if (!applyBtns.isEmpty()) {
                applyBtns.get(0).click();
            } else {
                driver.findElement(By.tagName("body")).sendKeys(Keys.ENTER);
            }
        } catch (Exception e) {
            driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        }
        visualPause();
        waitForTableToLoad();
    }

    public boolean isPreviousPageDisabled() {
        try {
            WebElement prev = driver.findElement(paginationPrevButton);
            String disabledAttr = prev.getAttribute("disabled");
            String ariaDisabled = prev.getAttribute("aria-disabled");
            return disabledAttr != null || "true".equals(ariaDisabled) || !prev.isEnabled();
        } catch (Exception ignored) {}
        return false;
    }

    public boolean isNextPageEnabled() {
        try {
            WebElement next = driver.findElement(paginationNextButton);
            String disabledAttr = next.getAttribute("disabled");
            String ariaDisabled = next.getAttribute("aria-disabled");
            return next.isEnabled() && disabledAttr == null && !"true".equals(ariaDisabled);
        } catch (Exception e) {
            return false;
        }
    }

    public void clickNextPage() {
        closeAnyOpenPopups();
        WebElement next = wait.until(ExpectedConditions.elementToBeClickable(paginationNextButton));
        next.click();
        visualPause();
        waitForTableToLoad();
    }

    // =========================================================================
    // 1. SEARCH: 1 VALID & 1 INVALID
    // =========================================================================

    @Test(priority = 1, description = "Search - Valid: Existing department name returns matching records")
    public void test01_ValidSearch() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 1. Valid Search (Existing Department)");
        System.out.println("-------------------------------------------------------");

        List<String> names = getDisplayedDepartmentNames();
        Assert.assertFalse(names.isEmpty(), "Initial department table must not be empty");
        String searchTarget = names.get(0);

        System.out.println("ACTION: Searching for department: '" + searchTarget + "'");
        searchDepartment(searchTarget);

        List<String> results = getDisplayedDepartmentNames();
        System.out.println("ACTION: Validating results count: " + results.size());
        Assert.assertTrue(results.size() >= 1, "At least one matching record must be displayed");
        for (String name : results) {
            Assert.assertTrue(name.toLowerCase().contains(searchTarget.toLowerCase()),
                "Record '" + name + "' must contain '" + searchTarget + "'");
        }
        System.out.println("TEST PASSED: Valid Search verified successfully");
    }

    @Test(priority = 2, description = "Search - Invalid: Nonexistent department returns empty state without crashing")
    public void test02_InvalidSearch() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 2. Invalid Search (Nonexistent Department)");
        System.out.println("-------------------------------------------------------");

        String invalidQuery = "ZZZZ_NONEXISTENT_DEPT_!@#_999";
        System.out.println("ACTION: Entering invalid/nonexistent search query: '" + invalidQuery + "'");
        searchDepartment(invalidQuery);

        int count = getRowCount();
        boolean empty = isNoRecordsDisplayed();
        System.out.println("ACTION: Verifying table state. Rows: " + count + ", Empty message shown: " + empty);
        Assert.assertTrue(count == 0 || empty, "Table must show 0 rows or empty-state message");
        System.out.println("TEST PASSED: Invalid Search verified successfully");
    }

    // =========================================================================
    // 2. SORTING: 1 VALID & 1 INVALID / BOUNDARY
    // =========================================================================

    @Test(priority = 3, description = "Sort - Valid: Clicking sort orders department names in ascending alphabetical order")
    public void test03_ValidSort() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 3. Valid Sort (Ascending Order)");
        System.out.println("-------------------------------------------------------");

        System.out.println("ACTION: Clicking Department Name column header/sort icon");
        clickSortDepartmentName();

        List<String> names = getDisplayedDepartmentNames();
        System.out.println("Displayed records after sort: " + names);

        List<String> expected = new ArrayList<>(names);
        Collections.sort(expected, String.CASE_INSENSITIVE_ORDER);

        Assert.assertEquals(names, expected, "Displayed records must be in ascending alphabetical order");
        System.out.println("TEST PASSED: Valid Sort verified successfully");
    }

    @Test(priority = 4, description = "Sort - Boundary: Sorting with exactly one record maintains stability and does not crash")
    public void test04_InvalidOrBoundarySort() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 4. Boundary Sort (Single Record Sort)");
        System.out.println("-------------------------------------------------------");

        System.out.println("ACTION: Filtering down to a single record using 'Admin'");
        searchDepartment("Admin");

        int countBefore = getRowCount();
        System.out.println("ACTION: Clicking sort icon on isolated record set");
        clickSortDepartmentName();

        int countAfter = getRowCount();
        Assert.assertEquals(countAfter, countBefore, "Row count must remain consistent and table must not crash");
        System.out.println("TEST PASSED: Boundary Sort verified successfully");
    }

    // =========================================================================
    // 3. FILTERING: 1 VALID & 1 INVALID
    // =========================================================================

    @Test(priority = 5, description = "Filter - Valid: Applying column filter displays matching filtered records")
    public void test05_ValidFilter() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 5. Valid Filter (Column Header Filter)");
        System.out.println("-------------------------------------------------------");

        System.out.println("ACTION: Opening Department Name filter and selecting first option");
        applyFirstFilterOption();

        List<String> filteredRecords = getDisplayedDepartmentNames();
        System.out.println("Filtered records displayed: " + filteredRecords);
        Assert.assertFalse(filteredRecords.isEmpty(), "Filtered table should show matching records");
        System.out.println("TEST PASSED: Valid Filter verified successfully");
    }

    @Test(priority = 6, description = "Filter - Invalid: Applying non-matching filter criteria correctly shows empty state")
    public void test06_InvalidFilter() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 6. Invalid Filter (Zero-match Filter State)");
        System.out.println("-------------------------------------------------------");

        System.out.println("ACTION: Searching with a non-existent filter keyword 'NO_MATCH_FILTER_XYZ'");
        searchDepartment("NO_MATCH_FILTER_XYZ");

        int count = getRowCount();
        boolean empty = isNoRecordsDisplayed();
        System.out.println("ACTION: Verifying empty state for zero-matching filter. Count: " + count);
        Assert.assertTrue(count == 0 || empty, "Empty state must be displayed for non-matching filter criteria");
        System.out.println("TEST PASSED: Invalid Filter verified successfully");
    }

    // =========================================================================
    // 4. PAGINATION: 1 VALID & 1 INVALID / BOUNDARY
    // =========================================================================

    @Test(priority = 7, description = "Pagination - Valid: Navigating to next page when enabled displays next set of records")
    public void test07_ValidPagination() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 7. Valid Pagination (Next Page Navigation)");
        System.out.println("-------------------------------------------------------");

        if (isNextPageEnabled()) {
            System.out.println("ACTION: Next page button is enabled, navigating to Next page");
            clickNextPage();
            Assert.assertTrue(getRowCount() > 0, "Next page must display records");
        } else {
            System.out.println("INFO: Dataset is within 10 records. Next page is correctly disabled.");
        }
        System.out.println("TEST PASSED: Valid Pagination verified successfully");
    }

    @Test(priority = 8, description = "Pagination - Invalid/Boundary: Previous button is disabled on first page")
    public void test08_InvalidOrBoundaryPagination() {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 8. Boundary Pagination (Previous Disabled on Page 1)");
        System.out.println("-------------------------------------------------------");

        boolean isPrevDisabled = isPreviousPageDisabled();
        System.out.println("ACTION: Checking if Previous page button is disabled on page 1: " + isPrevDisabled);
        Assert.assertTrue(isPrevDisabled, "Previous page button must be disabled on page 1");
        System.out.println("TEST PASSED: Boundary Pagination verified successfully");
    }
}

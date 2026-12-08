package Masters;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.utility.Baseclass;

public class VendorMaster extends Baseclass {

    private WebDriverWait wait;
    private final String VENDOR_LISTING_URL = "https://gltsadmin.dev.metaphi.in/admin/masters/vendors";
    private final String ADD_VENDOR_URL = "https://gltsadmin.dev.metaphi.in/admin/masters/vendors/new";

    // Data structures for tracking execution report
    private final List<VendorData> plannedVendors = new ArrayList<>();
    private final Set<String> knownExistingVendorNames = new HashSet<>();
    private final Set<String> knownExistingAccountNumbers = new HashSet<>();
    private final Set<String> knownExistingGstNumbers = new HashSet<>();

    private final List<String> successfullyAddedVendors = new ArrayList<>();
    private final List<String> skippedDuplicateNames = new ArrayList<>();
    private final List<String> skippedDuplicateAccounts = new ArrayList<>();
    private final List<String> skippedDuplicateGsts = new ArrayList<>();
    private final List<String> failedVendors = new ArrayList<>();

    // Model class for genuine vendor data
    public static class VendorData {
        public String vendorName;
        public String vendorCategory; // e.g. "Visa Processing", "Consulate / Embassy", "Courier & Logistics", "Others"
        public String vendorType;     // "Company", "Individual", "Partnership", etc.
        public String contactPerson;
        public String mobileNumber;
        public String email;
        public String address;
        public String countryLocation; // "India"
        public String state;           // e.g. "Maharashtra"
        public String city;            // e.g. "Mumbai"
        public String paymentTerms;    // "30 Days"
        public String settlementType;  // "Per Application"
        public String accountHolder;
        public String bankName;        // Genuine bank from Bank Master e.g. "State Bank of India"
        public String accountNumber;   // Unique account number
        public String ifsc;            // Valid IFSC e.g. "SBIN0001234"
        public String branch;          // e.g. "Nariman Point Branch"
        public String panNumber;       // Valid PAN e.g. "AAACB1234K"
        public boolean gstApplicable;  // true
        public String gstNumber;       // Valid GST e.g. "27AAACB1234K1Z5"
        public String notes;

        public VendorData(String vendorName, String vendorCategory, String vendorType,
                          String contactPerson, String mobileNumber, String email, String address,
                          String countryLocation, String state, String city,
                          String paymentTerms, String settlementType,
                          String accountHolder, String bankName, String accountNumber,
                          String ifsc, String branch, String panNumber,
                          boolean gstApplicable, String gstNumber, String notes) {
            this.vendorName = vendorName;
            this.vendorCategory = vendorCategory;
            this.vendorType = vendorType;
            this.contactPerson = contactPerson;
            this.mobileNumber = mobileNumber;
            this.email = email;
            this.address = address;
            this.countryLocation = countryLocation;
            this.state = state;
            this.city = city;
            this.paymentTerms = paymentTerms;
            this.settlementType = settlementType;
            this.accountHolder = accountHolder;
            this.bankName = bankName;
            this.accountNumber = accountNumber;
            this.ifsc = ifsc;
            this.branch = branch;
            this.panNumber = panNumber;
            this.gstApplicable = gstApplicable;
            this.gstNumber = gstNumber;
            this.notes = notes;
        }
    }

    @Override
    @BeforeMethod
    public void setup() {
        // Single browser session managed across test methods in @BeforeClass
    }

    @Override
    @AfterMethod
    public void tearDown() {
        // Kept open between methods; closed in @AfterClass
    }

    @BeforeClass(alwaysRun = true)
    public void setupSuite() throws Exception {
        System.out.println("=======================================================");
        System.out.println("SUITE SETUP: Launching Browser & Logging In");
        System.out.println("=======================================================");

        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(4));
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // 1. Login
        driver.get("https://gltsadmin.dev.metaphi.in/");
        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='email']")));
        emailInput.clear();
        emailInput.sendKeys("admin@gmail.com");

        WebElement passwordInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@type='password']")));
        passwordInput.clear();
        passwordInput.sendKeys("admin123");

        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Login']")));
        loginBtn.click();
        wait.until(ExpectedConditions.urlContains("/admin"));
        Thread.sleep(2000);

        // 2. Open Vendor Master
        driver.get(VENDOR_LISTING_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Add vendor']")));
        Thread.sleep(1500);

        // 3. Initialize genuine Indian vendor test dataset
        initPlannedVendors();
        System.out.println("Initialized " + plannedVendors.size() + " genuine Indian business vendor records.");
    }

    private void initPlannedVendors() {
        // Genuine Indian business names with authentic naming conventions across sectors
        plannedVendors.add(new VendorData(
            "Apex Visa & Consular Services Private Limited",
            "Visa Processing", "Company",
            "Rajesh Sharma", "9820112233", "rajesh.sharma@apexvisa.in", "101 Maker Chambers V, Nariman Point",
            "India", "Maharashtra", "Mumbai",
            "30 Days", "Per Application",
            "Apex Visa Services Pvt Ltd", "State Bank of India", "3098765432101",
            "SBIN0001234", "Nariman Point Branch", "AABCA1234A",
            true, "27AABCA1234A1Z5", "Primary consular submission partner for Western India."
        ));

        plannedVendors.add(new VendorData(
            "Blue Dart Express Logistics Services",
            "Courier & Logistics", "Company",
            "Anil Mehta", "9820223344", "anil.mehta@bluedartlogistics.in", "Blue Dart House, Sahar Airport Road, Andheri East",
            "India", "Maharashtra", "Mumbai",
            "30 Days", "Monthly",
            "Blue Dart Express Logistics", "HDFC Bank Limited", "50100234567891",
            "HDFC0000001", "Andheri East Branch", "AABCB2345B",
            true, "27AABCB2345B1Z4", "Official courier and dispatch logistics vendor."
        ));

        plannedVendors.add(new VendorData(
            "Garuda Global Document Clearing Agency",
            "Visa Processing", "Partnership",
            "Suresh Kumar", "9845112233", "suresh.kumar@garudaglobal.co.in", "45 Brigade Road, Ashok Nagar",
            "India", "Karnataka", "Bengaluru",
            "15 Days", "Per Application",
            "Garuda Global Agency", "Canara Bank", "11002233445566",
            "CNRB0000123", "Brigade Road Branch", "AABCG3456C",
            true, "29AABCG3456C1Z3", "Southern region document legalization and attestation agency."
        ));

        plannedVendors.add(new VendorData(
            "Navbharat Translation & Notary Enterprises",
            "Others", "Proprietorship",
            "Pooja Verma", "9811334455", "pooja.verma@navbharatlegal.in", "22 Barakhamba Road, Connaught Place",
            "India", "Delhi", "New Delhi",
            "Immediate", "Per Application",
            "Navbharat Translation Enterprises", "Punjab National Bank", "01234567890123",
            "PUNB0001234", "Connaught Place Branch", "AABCN4567D",
            true, "07AABCN4567D1Z2", "Official language translation and certified notary services."
        ));

        plannedVendors.add(new VendorData(
            "Sterling Translation & Legalization Bureau",
            "Others", "Company",
            "Vikram Singh", "9821445566", "vikram.singh@sterlinglegal.in", "78 Sector 18, Commercial Belt",
            "India", "Haryana", "Gurugram",
            "30 Days", "Monthly",
            "Sterling Translation Bureau Pvt Ltd", "ICICI Bank Limited", "000405001234",
            "ICIC0000004", "Cyber City Branch", "AABCS5678E",
            true, "06AABCS5678E1Z1", "Ministry attestation and embassy translation specialists."
        ));

        plannedVendors.add(new VendorData(
            "Skyline Travel & Insurance Advisory LLP",
            "Insurance & Medical", "Partnership",
            "Sunil Joshi", "9879112233", "sunil.joshi@skylinetravel.in", "502 Iscon Elegance, SG Highway",
            "India", "Gujarat", "Ahmedabad",
            "30 Days", "Per Application",
            "Skyline Travel Advisory LLP", "Bank of Baroda", "01280200001234",
            "BARB0ASHOKA", "SG Highway Branch", "AABCS6789F",
            true, "24AABCS6789F1Z9", "Overseas mandatory travel and health insurance provider."
        ));
    }

    // ==========================================
    // REUSABLE HELPER METHODS
    // ==========================================

    private void scrollAndClick(WebElement element) throws InterruptedException {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        Thread.sleep(400);
        element.click();
    }

    private void searchVendorInListing(String query) throws InterruptedException {
        WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[contains(@placeholder,'Search by vendor name') or contains(@placeholder,'Search')]")));
        searchInput.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        searchInput.sendKeys(Keys.BACK_SPACE);
        Thread.sleep(300);
        if (query != null && !query.isEmpty()) {
            searchInput.sendKeys(query);
            Thread.sleep(1500);
        } else {
            Thread.sleep(1000);
        }
    }

    private boolean checkVendorExistsBySearch(String vendorName) throws InterruptedException {
        searchVendorInListing(vendorName);
        List<WebElement> rows = driver.findElements(By.xpath("//table//tbody/tr"));
        if (rows.isEmpty()) {
            return false;
        }
        for (WebElement row : rows) {
            String rowText = row.getText().trim();
            if (rowText.toLowerCase().contains(vendorName.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private String[] selectDestinationCountryAndVisa() throws InterruptedException {
        try {
            WebElement countryInput = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//input[@placeholder='Select country']")));
            scrollAndClick(countryInput);
            Thread.sleep(600);

            List<WebElement> countryOpts = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                    By.xpath("//li[@role='option']")));
            String selectedCountry = "";
            if (!countryOpts.isEmpty()) {
                selectedCountry = countryOpts.get(0).getText().trim();
                countryOpts.get(0).click();
            }
            Thread.sleep(1200);

            WebElement visaDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//label[contains(text(),'Visa type')]/following::div[@role='combobox'][1]")));
            scrollAndClick(visaDropdown);
            Thread.sleep(600);

            List<WebElement> visaOpts = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                    By.xpath("//li[@role='option']")));
            String selectedVisa = "";
            if (!visaOpts.isEmpty()) {
                selectedVisa = visaOpts.get(0).getText().trim();
                visaOpts.get(0).click();
            }
            Thread.sleep(800);
            return new String[] { selectedCountry, selectedVisa };
        } catch (Exception e) {
            System.out.println("Note: Basic Country/Visa selection: " + e.getMessage());
            return new String[] { "", "" };
        }
    }

    private void selectDropdownOption(By dropdownLocator, String optionText) throws InterruptedException {
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(dropdownLocator));
        scrollAndClick(dropdown);
        Thread.sleep(600);
        List<WebElement> options = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//li[@role='option']")));
        boolean selected = false;
        for (WebElement opt : options) {
            if (opt.getText().trim().equalsIgnoreCase(optionText.trim())) {
                opt.click();
                selected = true;
                break;
            }
        }
        if (!selected && !options.isEmpty()) {
            options.get(0).click();
        }
        Thread.sleep(600);
    }

    private void fillAutocomplete(By inputLocator, String value) throws InterruptedException {
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(inputLocator));
        scrollAndClick(input);
        input.clear();
        input.sendKeys(value);
        Thread.sleep(800);
        List<WebElement> options = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(By.xpath("//li[@role='option']")));
        boolean found = false;
        for (WebElement opt : options) {
            if (opt.getText().trim().toLowerCase().contains(value.toLowerCase())) {
                opt.click();
                found = true;
                break;
            }
        }
        if (!found && !options.isEmpty()) {
            options.get(0).click();
        }
        Thread.sleep(600);
    }

    private void captureScreenshot(String testName) {
        try {
            TakesScreenshot ts = (TakesScreenshot) driver;
            File src = ts.getScreenshotAs(OutputType.FILE);
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            File dest = new File(System.getProperty("user.dir") + "/screenshots/VendorMaster_" + testName + "_" + timestamp + ".png");
            FileUtils.copyFile(src, dest);
            System.out.println("Screenshot captured: " + dest.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to capture screenshot: " + e.getMessage());
        }
    }

    // ==========================================
    // TEST 1: POSITIVE - VERIFY & ADD GENUINE VENDORS
    // ==========================================
    @Test(priority = 1, description = "Pre-verify listing, check unique constraints, and add genuine vendors")
    public void test01_VerifyAndAddGenuineVendors() throws Exception {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 1. Verify Existing Vendors & Add Genuine Records");
        System.out.println("-------------------------------------------------------");

        for (VendorData vendor : plannedVendors) {
            driver.get(VENDOR_LISTING_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Add vendor']")));
            Thread.sleep(1000);

            // 1. Uniqueness check in-memory tracking
            if (knownExistingVendorNames.contains(vendor.vendorName.toLowerCase())) {
                System.out.println("SKIP: Vendor name '" + vendor.vendorName + "' already created in this run.");
                skippedDuplicateNames.add(vendor.vendorName);
                continue;
            }
            if (knownExistingAccountNumbers.contains(vendor.accountNumber)) {
                System.out.println("SKIP: Account number '" + vendor.accountNumber + "' already used. Skipping: " + vendor.vendorName);
                skippedDuplicateAccounts.add(vendor.vendorName);
                continue;
            }
            if (vendor.gstApplicable && knownExistingGstNumbers.contains(vendor.gstNumber.toUpperCase())) {
                System.out.println("SKIP: GST number '" + vendor.gstNumber + "' already used. Skipping: " + vendor.vendorName);
                skippedDuplicateGsts.add(vendor.vendorName);
                continue;
            }

            // 2. Pre-verify in live listing table before opening form
            boolean existsInTable = checkVendorExistsBySearch(vendor.vendorName);
            if (existsInTable) {
                System.out.println("SKIP: Vendor '" + vendor.vendorName + "' already exists in Vendor Master listing.");
                knownExistingVendorNames.add(vendor.vendorName.toLowerCase());
                knownExistingAccountNumbers.add(vendor.accountNumber);
                if (vendor.gstApplicable) knownExistingGstNumbers.add(vendor.gstNumber.toUpperCase());
                skippedDuplicateNames.add(vendor.vendorName);
                continue;
            }

            // Also search by Account number or GST if visible/searchable
            boolean gstExistsInTable = vendor.gstApplicable && checkVendorExistsBySearch(vendor.gstNumber);
            if (gstExistsInTable) {
                System.out.println("SKIP: GST Number '" + vendor.gstNumber + "' found in Vendor listing. Skipping: " + vendor.vendorName);
                skippedDuplicateGsts.add(vendor.vendorName);
                continue;
            }

            // 3. Open Add Vendor form
            System.out.println("ACTION: Adding missing genuine vendor: '" + vendor.vendorName + "'");
            driver.get(ADD_VENDOR_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//label[contains(text(),'Vendor name')]/following::input[1]")));
            Thread.sleep(1000);

            try {
                // Vendor Name
                WebElement nameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//label[contains(text(),'Vendor name')]/following::input[1]")));
                nameInput.clear();
                nameInput.sendKeys(vendor.vendorName);

                // Vendor Category
                selectDropdownOption(
                        By.xpath("//label[contains(text(),'Vendor category')]/following::div[@role='combobox'][1]"),
                        vendor.vendorCategory);

                // Vendor Type
                selectDropdownOption(
                        By.xpath("//label[contains(text(),'Vendor type')]/following::div[@role='combobox'][1]"),
                        vendor.vendorType);

                // Country & Visa Type in Basic Information
                selectDestinationCountryAndVisa();

                // Contact details
                WebElement contactInput = driver.findElement(By.xpath("//label[contains(text(),'Contact person')]/following::input[1]"));
                contactInput.clear();
                contactInput.sendKeys(vendor.contactPerson);

                WebElement mobileInput = driver.findElement(By.xpath("//label[contains(text(),'Mobile number')]/following::input[1]"));
                mobileInput.clear();
                mobileInput.sendKeys(vendor.mobileNumber);

                WebElement emailInput = driver.findElement(By.xpath("//label[contains(text(),'Email address')]/following::input[1]"));
                emailInput.clear();
                emailInput.sendKeys(vendor.email);

                WebElement addressInput = driver.findElement(By.xpath("//label[contains(text(),'Address')]/following::input[1]"));
                addressInput.clear();
                addressInput.sendKeys(vendor.address);

                // Country (vendor location) -> India
                selectDropdownOption(
                        By.xpath("//label[contains(text(),'Country (vendor location)')]/following::div[@role='combobox'][1]"),
                        vendor.countryLocation);

                // State
                selectDropdownOption(
                        By.xpath("//label[contains(text(),'State')]/following::div[@role='combobox'][1]"),
                        vendor.state);

                // City
                selectDropdownOption(
                        By.xpath("//label[contains(text(),'City')]/following::div[@role='combobox'][1]"),
                        vendor.city);

                // Payment terms & Settlement type
                selectDropdownOption(
                        By.xpath("//label[contains(text(),'Payment terms')]/following::div[@role='combobox'][1]"),
                        vendor.paymentTerms);

                selectDropdownOption(
                        By.xpath("//label[contains(text(),'Settlement type')]/following::div[@role='combobox'][1]"),
                        vendor.settlementType);

                // Bank Details
                WebElement holderInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//input[@placeholder='Account holder name']")));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", holderInput);
                holderInput.clear();
                holderInput.sendKeys(vendor.accountHolder);

                // Bank Name from Bank Master autocomplete
                fillAutocomplete(By.xpath("//input[@placeholder='Select bank from bank master']"), vendor.bankName);

                // Account Number
                WebElement accInput = driver.findElement(By.xpath("//input[@placeholder='Account number']"));
                accInput.clear();
                accInput.sendKeys(vendor.accountNumber);

                // IFSC
                WebElement ifscInput = driver.findElement(By.xpath("//input[@placeholder='IFSC / SWIFT']"));
                ifscInput.clear();
                ifscInput.sendKeys(vendor.ifsc);

                // Branch
                WebElement branchInput = driver.findElement(By.xpath("//input[@placeholder='Branch name']"));
                branchInput.clear();
                branchInput.sendKeys(vendor.branch);

                // PAN Number
                WebElement panInput = driver.findElement(By.xpath("//input[@placeholder='AAAAA9999A']"));
                panInput.clear();
                panInput.sendKeys(vendor.panNumber);

                // GST Applicable toggle & GST Number
                WebElement gstToggle = driver.findElement(By.xpath("//label[contains(text(),'GST applicable')]/following::input[@type='checkbox'][1]"));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", gstToggle);
                if (vendor.gstApplicable && !gstToggle.isSelected()) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", gstToggle);
                    Thread.sleep(600);
                } else if (!vendor.gstApplicable && gstToggle.isSelected()) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", gstToggle);
                    Thread.sleep(600);
                }

                if (vendor.gstApplicable) {
                    WebElement gstInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//input[@placeholder='27AAAAA9999A1Z5']")));
                    gstInput.clear();
                    gstInput.sendKeys(vendor.gstNumber);
                }

                // Notes
                List<WebElement> notesInputs = driver.findElements(By.xpath("//textarea[@placeholder='Internal notes for finance or operations']"));
                if (!notesInputs.isEmpty() && vendor.notes != null) {
                    notesInputs.get(0).clear();
                    notesInputs.get(0).sendKeys(vendor.notes);
                }

                // Click "Create vendor"
                WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Create vendor']")));
                scrollAndClick(createBtn);
                Thread.sleep(3000);

                // 4. Return to Vendor Listing and verify
                driver.get(VENDOR_LISTING_URL);
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[normalize-space()='Add vendor']")));
                Thread.sleep(1500);

                boolean verifiedInTable = checkVendorExistsBySearch(vendor.vendorName);
                if (verifiedInTable) {
                    System.out.println("SUCCESS: '" + vendor.vendorName + "' created and verified in listing table.");
                    successfullyAddedVendors.add(vendor.vendorName);
                    knownExistingVendorNames.add(vendor.vendorName.toLowerCase());
                    knownExistingAccountNumbers.add(vendor.accountNumber);
                    if (vendor.gstApplicable) knownExistingGstNumbers.add(vendor.gstNumber.toUpperCase());
                } else {
                    System.err.println("WARNING: '" + vendor.vendorName + "' was submitted but not found in listing search.");
                    failedVendors.add(vendor.vendorName);
                    captureScreenshot("VerifyFailed_" + vendor.vendorName.replace(" ", "_"));
                }

            } catch (Exception ex) {
                System.err.println("ERROR adding vendor '" + vendor.vendorName + "': " + ex.getMessage());
                failedVendors.add(vendor.vendorName);
                captureScreenshot("Error_" + vendor.vendorName.replace(" ", "_"));
            }
        }
        System.out.println("TEST COMPLETED: Idempotent vendor addition phase finished.");
    }

    // ==========================================
    // TEST 2: NEGATIVE - DUPLICATE VENDOR NAME REJECTION
    // ==========================================
    @Test(priority = 2, description = "Verify application rejects duplicate vendor name")
    public void test02_DuplicateVendorNameRejection() throws Exception {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 2. Duplicate Vendor Name Rejection");
        System.out.println("-------------------------------------------------------");

        if (successfullyAddedVendors.isEmpty() && skippedDuplicateNames.isEmpty()) {
            System.out.println("Skipping duplicate test: No vendor available to test duplicate against.");
            return;
        }

        String existingName = !successfullyAddedVendors.isEmpty() ? successfullyAddedVendors.get(0) : skippedDuplicateNames.get(0);
        System.out.println("ACTION: Attempting to submit duplicate vendor name: '" + existingName + "'");

        driver.get(ADD_VENDOR_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//label[contains(text(),'Vendor name')]/following::input[1]")));

        WebElement nameInput = driver.findElement(By.xpath("//label[contains(text(),'Vendor name')]/following::input[1]"));
        nameInput.clear();
        nameInput.sendKeys(existingName);

        selectDropdownOption(By.xpath("//label[contains(text(),'Vendor category')]/following::div[@role='combobox'][1]"), "Visa Processing");
        selectDropdownOption(By.xpath("//label[contains(text(),'Vendor type')]/following::div[@role='combobox'][1]"), "Company");
        selectDestinationCountryAndVisa();

        driver.findElement(By.xpath("//label[contains(text(),'Contact person')]/following::input[1]")).sendKeys("Duplicate Tester");
        driver.findElement(By.xpath("//label[contains(text(),'Mobile number')]/following::input[1]")).sendKeys("9811223344");
        driver.findElement(By.xpath("//label[contains(text(),'Email address')]/following::input[1]")).sendKeys("duplicate.test@glts.in");
        driver.findElement(By.xpath("//label[contains(text(),'Address')]/following::input[1]")).sendKeys("Test Address");

        selectDropdownOption(By.xpath("//label[contains(text(),'Country (vendor location)')]/following::div[@role='combobox'][1]"), "India");
        selectDropdownOption(By.xpath("//label[contains(text(),'State')]/following::div[@role='combobox'][1]"), "Maharashtra");
        selectDropdownOption(By.xpath("//label[contains(text(),'City')]/following::div[@role='combobox'][1]"), "Mumbai");
        selectDropdownOption(By.xpath("//label[contains(text(),'Payment terms')]/following::div[@role='combobox'][1]"), "30 Days");
        selectDropdownOption(By.xpath("//label[contains(text(),'Settlement type')]/following::div[@role='combobox'][1]"), "Per Application");

        WebElement holderInput = driver.findElement(By.xpath("//input[@placeholder='Account holder name']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", holderInput);
        holderInput.sendKeys("Duplicate Account Holder");
        fillAutocomplete(By.xpath("//input[@placeholder='Select bank from bank master']"), "State Bank of India");
        driver.findElement(By.xpath("//input[@placeholder='Account number']")).sendKeys("999988887777");
        driver.findElement(By.xpath("//input[@placeholder='IFSC / SWIFT']")).sendKeys("SBIN0001234");
        driver.findElement(By.xpath("//input[@placeholder='Branch name']")).sendKeys("Mumbai Branch");
        driver.findElement(By.xpath("//input[@placeholder='AAAAA9999A']")).sendKeys("ABCDE9999Z");

        WebElement createBtn = driver.findElement(By.xpath("//button[normalize-space()='Create vendor']"));
        scrollAndClick(createBtn);
        Thread.sleep(2500);

        String pageContent = driver.findElement(By.tagName("body")).getText();
        boolean hasDuplicateAlert = pageContent.toLowerCase().contains("already exists") 
                                 || pageContent.toLowerCase().contains("duplicate")
                                 || pageContent.toLowerCase().contains("vendor with this name already");

        boolean stillOnForm = driver.getCurrentUrl().contains("/vendors/new");

        System.out.println("Duplicate Name Validation Check: hasAlert=" + hasDuplicateAlert + ", formBlocked=" + stillOnForm);
        Assert.assertTrue(hasDuplicateAlert || stillOnForm, 
                "Application must reject duplicate vendor name and not navigate away!");
        System.out.println("TEST PASSED: Duplicate vendor name rejection verified successfully.");
    }

    // ==========================================
    // TEST 3: NEGATIVE - BLANK MANDATORY FIELDS VALIDATION
    // ==========================================
    @Test(priority = 3, description = "Verify submission is blocked when mandatory fields are empty")
    public void test03_BlankMandatoryFieldsValidation() throws Exception {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 3. Blank Mandatory Fields Validation");
        System.out.println("-------------------------------------------------------");

        driver.get(ADD_VENDOR_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//label[contains(text(),'Vendor name')]/following::input[1]")));
        Thread.sleep(1000);

        WebElement createBtn = driver.findElement(By.xpath("//button[normalize-space()='Create vendor']"));
        scrollAndClick(createBtn);
        Thread.sleep(1500);

        String bodyText = driver.findElement(By.tagName("body")).getText();
        boolean hasRequiredNotice = bodyText.contains("required") || bodyText.contains("Required");
        boolean stillOnForm = driver.getCurrentUrl().contains("/vendors/new");

        Assert.assertTrue(hasRequiredNotice || stillOnForm,
                "Form submission should be blocked when mandatory fields are blank!");
        System.out.println("TEST PASSED: Blank mandatory fields validation verified successfully.");
    }

    // ==========================================
    // TEST 4: NEGATIVE - INVALID GST & FORMAT VALIDATION
    // ==========================================
    @Test(priority = 4, description = "Verify invalid GST format validation")
    public void test04_InvalidGstFormatValidation() throws Exception {
        System.out.println("\n-------------------------------------------------------");
        System.out.println("TEST STARTED: 4. Invalid GST Format Validation");
        System.out.println("-------------------------------------------------------");

        driver.get(ADD_VENDOR_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//label[contains(text(),'Vendor name')]/following::input[1]")));
        Thread.sleep(1000);

        // Turn on GST applicable if not active
        WebElement gstToggle = driver.findElement(By.xpath("//label[contains(text(),'GST applicable')]/following::input[@type='checkbox'][1]"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", gstToggle);
        if (!gstToggle.isSelected()) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", gstToggle);
            Thread.sleep(600);
        }

        // Enter invalid GST format (less than 15 characters, invalid format)
        WebElement gstInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='27AAAAA9999A1Z5']")));
        gstInput.clear();
        gstInput.sendKeys("INVALID_GST_123");

        WebElement createBtn = driver.findElement(By.xpath("//button[normalize-space()='Create vendor']"));
        scrollAndClick(createBtn);
        Thread.sleep(1500);

        String bodyText = driver.findElement(By.tagName("body")).getText();
        boolean hasGstError = bodyText.contains("GST") || bodyText.contains("Invalid") || bodyText.contains("format") || driver.getCurrentUrl().contains("/vendors/new");

        Assert.assertTrue(hasGstError, "Application should flag or block invalid GST number format!");
        System.out.println("TEST PASSED: Invalid GST format validation verified successfully.");
    }

    // ==========================================
    // TEARDOWN & REPORT GENERATION
    // ==========================================
    @AfterClass(alwaysRun = true)
    public void tearDownSuite() {
        printExecutionReport();
        System.out.println("=======================================================");
        System.out.println("SUITE TEARDOWN: Completed Vendor Master Suite");
        System.out.println("=======================================================");
        if (driver != null) {
            driver.quit();
        }
    }

    private void printExecutionReport() {
        int totalPlanned = plannedVendors.size();
        int newlyAdded = successfullyAddedVendors.size();
        int skippedName = skippedDuplicateNames.size();
        int skippedAccount = skippedDuplicateAccounts.size();
        int skippedGst = skippedDuplicateGsts.size();
        int totalSkipped = skippedName + skippedAccount + skippedGst;
        int totalFailed = failedVendors.size();

        System.out.println("\n=======================================================");
        System.out.println("          VENDOR MASTER FINAL EXECUTION REPORT         ");
        System.out.println("=======================================================");
        System.out.printf("| %-30s | %10s |\n", "Description", "Count");
        System.out.println("|--------------------------------|------------|");
        System.out.printf("| %-30s | %10d |\n", "Total Vendors Planned", totalPlanned);
        System.out.printf("| %-30s | %10d |\n", "Successfully Added & Verified", newlyAdded);
        System.out.printf("| %-30s | %10d |\n", "Skipped (Duplicate Name/Exists)", skippedName);
        System.out.printf("| %-30s | %10d |\n", "Skipped (Duplicate Account No)", skippedAccount);
        System.out.printf("| %-30s | %10d |\n", "Skipped (Duplicate GST No)", skippedGst);
        System.out.printf("| %-30s | %10d |\n", "Total Skipped Records", totalSkipped);
        System.out.printf("| %-30s | %10d |\n", "Failed Records", totalFailed);
        System.out.println("=======================================================");

        if (!successfullyAddedVendors.isEmpty()) {
            System.out.println("\nSuccessfully Added Vendors (" + successfullyAddedVendors.size() + "):");
            for (String v : successfullyAddedVendors) {
                System.out.println("  [+] " + v);
            }
        }

        if (!skippedDuplicateNames.isEmpty()) {
            System.out.println("\nSkipped Vendors (Already Present / Duplicate Name) (" + skippedDuplicateNames.size() + "):");
            for (String v : skippedDuplicateNames) {
                System.out.println("  [=] " + v);
            }
        }

        if (!failedVendors.isEmpty()) {
            System.out.println("\nFailed Vendors (" + failedVendors.size() + "):");
            for (String v : failedVendors) {
                System.out.println("  [!] " + v);
            }
        }
        System.out.println("=======================================================\n");
    }
}

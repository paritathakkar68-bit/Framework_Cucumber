package stepdefinitions;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentHtmlReporter;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import io.cucumber.java.*;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.ie.InternetExplorerDriver;
import org.openqa.selenium.ie.InternetExplorerOptions;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.safari.SafariDriver;
import utils.PropertiesUtil;

import java.net.URI;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Hooks
{

    private static ExtentReports extent;
    private static ExtentTest extentTest;
    private static WebDriver driver;

    @BeforeAll
    public static void setupExtentReport() {
        ExtentHtmlReporter htmlReporter = new ExtentHtmlReporter("reports/extent-report.html");
        extent = new ExtentReports();
        extent.attachReporter(htmlReporter);
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java Version", System.getProperty("java.version"));
    }

    @Before
    public void beforeScenario(Scenario scenario) {
        // Create test for Extent Report
        extentTest = extent.createTest(scenario.getName());

        // Initialize browser from properties file
        String browser = PropertiesUtil.getProperty("browser");
        String headlessProp = PropertiesUtil.getProperty("headless");
        boolean headless = "true".equalsIgnoreCase(headlessProp);

        try {
            if ("firefox".equalsIgnoreCase(browser)) {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("--headless");
                }
                driver = new FirefoxDriver(options);

            } else if ("chrome".equalsIgnoreCase(browser)) {
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--disable-notifications");
                options.addArguments("start-maximized");
                options.addArguments("--disable-infobars");
                options.addArguments("--disable-dev-shm-usage");
                options.addArguments("--no-sandbox");
                options.addArguments("--disable-gpu");
                options.addArguments("--disable-browser-side-navigation");

                if (headless) {
                    options.addArguments("--headless");
                    options.addArguments("--window-size=1920,1080");
                    options.addArguments("--disable-extensions");
                    options.addArguments("--proxy-server='direct://'");
                    options.addArguments("--proxy-bypass-list=*");
                    options.addArguments("--ignore-certificate-errors");
                }

                driver = new ChromeDriver(options);

            } else if ("ie".equalsIgnoreCase(browser)) {
                WebDriverManager.iedriver().setup();
                InternetExplorerOptions options = new InternetExplorerOptions();
                options.introduceFlakinessByIgnoringSecurityDomains();
                options.setCapability(CapabilityType.ACCEPT_INSECURE_CERTS, true);
                driver = new InternetExplorerDriver(options);

            } else if ("safari".equalsIgnoreCase(browser) && isSafariSupportedPlatform()) {
                driver = new SafariDriver();

            } else {
                throw new IllegalStateException("Unknown or unsupported browser: " + browser);
            }

            driver.manage().window().maximize();
            logInfo("WebDriver initialized for browser: " + browser + (headless ? " in headless mode" : ""));

        } catch (Exception e) {
            logFail("Could not initialize browser: " + browser + ". Exception: " + e.getMessage());
            throw new RuntimeException("WebDriver initialization failed", e);
        }
    }

    @After
    public void afterScenario(Scenario scenario) {
        if (driver != null) {
            if (scenario.isFailed()) {
                try {
                    byte[] screenshotBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                    String screenshotPath = saveScreenshotToFile(screenshotBytes, scenario);

                    extentTest.fail("Scenario Failed: " + scenario.getName())
                            .addScreenCaptureFromPath(screenshotPath);

                    scenario.attach(screenshotBytes, "image/png", "Failure Screenshot");

                } catch (Exception e) {
                    extentTest.warning("Failed to capture screenshot: " + e.getMessage());
                }
            } else {
                extentTest.pass("Scenario passed");
            }

            driver.quit();
            driver = null;
        }

        extent.flush();
    }

    @AfterAll
    public static void tearDownExtentReport() {
        if (extent != null) {
            extent.flush();
        }
    }

    // Save screenshots to reports/screenshots folder
    private String saveScreenshotToFile(byte[] screenshotBytes, Scenario scenario) throws Exception {
        String featureName = "unknown";
        try {
            URI uri = scenario.getUri();
            if (uri != null) {
                String rawPath = uri.getPath();
                featureName = rawPath.substring(rawPath.lastIndexOf("/") + 1).replace(".feature", "");
            }
        } catch (Exception ignored) { }

        String scenarioName = scenario.getName().replaceAll("[^a-zA-Z0-9]", "_");
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());

        String screenshotFileName = featureName + "__" + scenarioName + "__" + timeStamp + ".png";
        Path screenshotPath = Paths.get("reports/screenshots", screenshotFileName);

        Files.createDirectories(screenshotPath.getParent());
        Files.write(screenshotPath, screenshotBytes);

        return screenshotPath.toString();
    }

    private boolean isSafariSupportedPlatform() {
        return System.getProperty("os.name").toLowerCase().contains("mac");
    }

    // Logging helpers for Extent Report
    public static void logInfo(String message) {
        if (extentTest != null) {
            extentTest.info(message);
        }
        System.out.println("[INFO] " + message);
    }

    public static void logPass(String message) {
        if (extentTest != null) {
            extentTest.pass(message);
        }
        System.out.println("[PASS] " + message);
    }

    public static void logFail(String message) {
        if (extentTest != null) {
            extentTest.fail(message);
        }
        System.out.println("[FAIL] " + message);
    }

    public static void logWarning(String message) {
        if (extentTest != null) {
            extentTest.warning(message);
        }
        System.out.println("[WARN] " + message);
    }

    public static WebDriver getDriver() {
        return driver;
    }
}


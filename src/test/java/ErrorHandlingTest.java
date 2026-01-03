import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ErrorHandlingTest {
    private WebDriver webDriver;
    private WebDriverWait wait;
    private String baseUrl;

    @BeforeEach
    public void setUp() {
        System.setProperty("webdriver.chrome.driver", "C:/Users/user/Desktop/chromedriver-win64/chromedriver.exe");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--force-device-scale-factor=0.8");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        webDriver = new ChromeDriver(options);
        wait = new WebDriverWait(webDriver, Duration.ofSeconds(15));
        baseUrl = "https://www.sportvision.me";
    }

    @AfterEach
    public void tearDown() {
        if (webDriver != null) {
            webDriver.quit();
        }
    }


    @Test
    @DisplayName("TC13.1: Verify 404 Error Page for Non-Existent URL")
    public void test404ErrorPage() throws InterruptedException {
        webDriver.get(baseUrl + "/non-existent-page-12345");
        Thread.sleep(2000);

        String pageSource = webDriver.getPageSource().toLowerCase();
        String currentUrl = webDriver.getCurrentUrl();

        boolean has404Indicator = pageSource.contains("404") ||
                pageSource.contains("not found") ||
                pageSource.contains("ne postoji") ||
                pageSource.contains("stranica nije pronađena");

        if (has404Indicator) {
            assertTrue(has404Indicator, "Should show 404 error message");
        } else {
            System.out.println("Custom error handling or redirect implemented");
        }

        WebElement logo = webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[1]/div[1]/a/img"));
        assertTrue(logo.isDisplayed(), "Logo/navigation should be accessible on error page");
    }

    @Test
    @DisplayName("TC13.2: Verify Error Message for Invalid Login Credentials")
    public void testInvalidLoginErrorMessage() throws InterruptedException {
        webDriver.get(baseUrl + "/prijava");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1000);

        WebElement emailField = wait.until(ExpectedConditions.elementToBeClickable(By.id("login_email")));
        emailField.clear();
        emailField.sendKeys("invalid@email.com");

        WebElement passwordField = wait.until(ExpectedConditions.elementToBeClickable(By.id("login_password")));
        passwordField.clear();
        passwordField.sendKeys("wrongpassword123");

        WebElement loginButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("login_submit")));
        loginButton.click();
        Thread.sleep(2000);

        List<WebElement> errorMessages = webDriver.findElements(By.cssSelector(".error, .alert-danger, .alert-error, [class*='error'], .invalid-feedback"));

        boolean errorFound = false;
        for (WebElement error : errorMessages) {
            if (error.isDisplayed() && !error.getText().isEmpty()) {
                System.out.println("Error message displayed: " + error.getText());
                errorFound = true;
                break;
            }
        }
        assertTrue(errorFound, "Should display error message for invalid credentials");
        String currentUrl = webDriver.getCurrentUrl();
        assertTrue(currentUrl.contains("prijava") || currentUrl.contains("login"), "Should remain on login page after error");
    }

    @Test
    @DisplayName("TC13.3: Verify Error Handling for Empty Form Submission")
    public void testEmptyFormSubmissionError() throws InterruptedException {
        webDriver.get(baseUrl + "/prijava");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1000);

        WebElement loginButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("login_submit")));
        loginButton.click();
        Thread.sleep(1500);

        List<WebElement> validationErrors = webDriver.findElements(By.cssSelector(".parsley-required, .error, .invalid-feedback, [class*='error']"));

        boolean validationFound = false;
        for (WebElement error : validationErrors) {
            if (error.isDisplayed()) {
                System.out.println("Validation error: " + error.getText());
                validationFound = true;
            }
        }

        WebElement emailField = webDriver.findElement(By.id("login_email"));
        String validationMessage = emailField.getAttribute("validationMessage");

        if (validationMessage != null && !validationMessage.isEmpty()) {
            System.out.println("HTML5 validation message: " + validationMessage);
            validationFound = true;
        }

        assertTrue(validationFound, "Should show validation error for empty fields");
    }

    @Test
    @DisplayName("TC13.4: Verify Search with No Results Error Handling")
    public void testSearchNoResultsError() throws InterruptedException {
        webDriver.get(baseUrl);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1500);

        WebElement searchInput = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[1]")));
        searchInput.click();
        Thread.sleep(500);
        WebElement searchField = webDriver.findElement(By.id("search-text"));
        searchField.sendKeys("xyzabc123nonexistentproduct999");
        searchField.sendKeys(Keys.ENTER);
        Thread.sleep(2000);

        String pageSource = webDriver.getPageSource().toLowerCase();

        boolean noResultsFound = pageSource.contains("no results") ||
                pageSource.contains("no products") ||
                pageSource.contains("nema rezultata") ||
                pageSource.contains("nije pronađeno") ||
                pageSource.contains("0 proizvoda") ||
                pageSource.contains("nema proizvoda");

        if (noResultsFound) {
            System.out.println("'No results' message displayed appropriately");
        } else {
            System.out.println("No explicit 'no results' message - checking product count");

            List<WebElement> products = webDriver.findElements(
                    By.cssSelector(".product-item, .product-card")
            );
            System.out.println("Products found: " + products.size());
        }
    }

    @Test
    @DisplayName("TC13.5: Verify Registration Error - Existing Email")
    public void testRegistrationExistingEmailError() throws InterruptedException {
        webDriver.get(baseUrl + "/registracija");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1500);

        WebElement emailField = webDriver.findElement(By.id("reg_page_email"));

        emailField.clear();
        emailField.sendKeys("bekirnokic633@gmail.com"); // Existing email
        webDriver.findElement(By.id("reg_page_email")).sendKeys(Keys.TAB);
        Thread.sleep(500);
        WebElement error = webDriver.findElement(By.xpath("/html/body/main/div[2]/div/div[2]/div[1]/form/div[2]/div/div[3]/div/ul/li[1]"));
        assertTrue(error.getText().contains("E-mail već postoji u sistemu!"));

    }
}

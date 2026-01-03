import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class SecurityTest {
    private WebDriver webDriver;
    private WebDriverWait wait;
    private String baseUrl;
    private static final String TEST_EMAIL = "bekirnokic633@gmail.com";
    private static final String TEST_PASSWORD = "-";

    @BeforeEach
    public void setUp() {
        System.setProperty("webdriver.chrome.driver", "C:/Users/user/Desktop/chromedriver-win64/chromedriver.exe");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--force-device-scale-factor=0.8");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--start-maximized");
        webDriver = new ChromeDriver(options);
        wait = new WebDriverWait(webDriver, Duration.ofSeconds(15));
        baseUrl = "https://www.sportvision.me";
    }
    @AfterEach
    public void tearDown(){
        if (webDriver != null) {
            webDriver.quit();
        }
    }
    private void performLogin() throws InterruptedException {
        webDriver.get(baseUrl + "/prijava");
        Thread.sleep(1000);

        WebElement emailField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login_email")));
        emailField.sendKeys(TEST_EMAIL);
        Thread.sleep(500);

        WebElement passwordField = webDriver.findElement(By.id("login_password"));
        passwordField.sendKeys(TEST_PASSWORD);
        Thread.sleep(500);

        WebElement loginButton = webDriver.findElement(By.id("login_submit"));
        loginButton.click();
        Thread.sleep(2000);
    }

    @Test
    @DisplayName("TC7.1: Verify Site Enforces HTTPS")
    public void testHttpsEnforcement() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(1500);

        String currentUrl = webDriver.getCurrentUrl();
        assertTrue(currentUrl.startsWith("https://"), "Site should use HTTPS protocol");

        String httpUrl = baseUrl.replace("https://", "http://");
        webDriver.get(httpUrl);
        Thread.sleep(2000);

        String redirectedUrl = webDriver.getCurrentUrl();
        assertTrue(redirectedUrl.startsWith("https://"), "HTTP should redirect to HTTPS");
    }
    @Test
    @DisplayName("TC7.2: Verify Login Page is Secure")
    public void testLoginSecurity() throws InterruptedException {
        webDriver.get(baseUrl + "/prijava");
        Thread.sleep(1500);

        String currentUrl = webDriver.getCurrentUrl();
        assertTrue(currentUrl.startsWith("https://"), "Login page must be served over HTTPS");
        assertTrue(currentUrl.contains("prijava"), "Should be on login page");
    }

    @Test
    @DisplayName("TC7.3: Verify Secure Cookie Handling")
    public void testSecureCookies() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(2000);

        Set<Cookie> cookies = webDriver.manage().getCookies();

        System.out.println("Found " + cookies.size() + " cookies:");

        boolean hasSecureCookies = false;
        for (org.openqa.selenium.Cookie cookie : cookies) {
            System.out.println("Cookie: " + cookie.getName());
            System.out.println("- Secure: " + cookie.isSecure());
            System.out.println("- HttpOnly: " + cookie.isHttpOnly());
            System.out.println("-Domain: " + cookie.getDomain());
            String cookieName = cookie.getName().toLowerCase();
            if (cookieName.contains("session") ||
                    cookieName.contains("cart") ||
                    cookieName.contains("token") ||
                    cookieName.contains("auth")) {

                assertTrue(cookie.isSecure(), "Cookie '" + cookie.getName() + "' should have the 'Secure' flag");
                hasSecureCookies = true;
            }
        }
    }

    @Test
    @DisplayName("TC7.4: Verify Session Destroyed After Logout")
    public void testSessionTermination() throws InterruptedException {
        performLogin();

        String loggedInUrl = webDriver.getCurrentUrl();
        assertFalse(loggedInUrl.contains("prijava"), "Should be logged in (not on login page)");

        WebElement logoutLink = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("/html/body/header/div/div[1]/div/div/div[3]/nav/ul/li[2]/a")));
        logoutLink.click();
        Thread.sleep(2000);

        webDriver.get(baseUrl + "/profil");
        Thread.sleep(2000);

        String currentUrl = webDriver.getCurrentUrl();
        assertTrue(currentUrl.contains("prijava") || !currentUrl.contains("profil"), "User should not access profile page after logout");
    }

    @Test
    @DisplayName("TC7.5: Verify Password Reset Page Security")
    public void testPasswordResetSecurity() throws InterruptedException {
        webDriver.get(baseUrl + "/prijava");
        Thread.sleep(1000);

        WebElement forgotPasswordLink = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("/html/body/main/div[2]/div/div[2]/div[1]/div[2]/form/div[4]/div/div/div/a")));
        forgotPasswordLink.click();
        Thread.sleep(1500);

        String currentUrl = webDriver.getCurrentUrl();
        assertTrue(currentUrl.startsWith("https://"), "Password reset page must use HTTPS");
    }

    @Test
    @DisplayName("TC7.6: Verify Checkout Process Security")
    public void testCheckoutSecurity() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        Thread.sleep(2000);

        try {
            List<WebElement> addButtons = webDriver.findElements(By.id("nb_addToCartButton"));
            if (!addButtons.isEmpty()) {
                addButtons.get(0).click();
                Thread.sleep(2000);
            }
        } catch (Exception e) {
            System.out.println("Could not add item to cart for checkout test");
        }
        webDriver.get(baseUrl + "/korpa");
        Thread.sleep(1500);

        String cartUrl = webDriver.getCurrentUrl();
        assertTrue(cartUrl.startsWith("https://"), "Cart page must use HTTPS");
        try {
            webDriver.get(baseUrl + "/kupovina");
            Thread.sleep(1500);

            String checkoutUrl = webDriver.getCurrentUrl();
            assertTrue(checkoutUrl.startsWith("https://"), "Checkout page must use HTTPS");
        } catch (Exception e) {
            System.out.println("Checkout might require login or items in cart");
        }
    }

    @Test
    @DisplayName("TC7.7: Verify No Mixed Content")
    public void testNoMixedContent() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(2000);
        LogEntries logs = webDriver.manage().logs().get(LogType.BROWSER);
        List<LogEntry> logList = logs.getAll();

        boolean hasMixedContent = false;
        for (LogEntry entry : logList) {
            String message = entry.getMessage().toLowerCase();
            if (message.contains("mixed content") ||
                    message.contains("insecure") ||
                    (message.contains("blocked") && message.contains("http://"))) {
                hasMixedContent = true;
            }
        }

        assertFalse(hasMixedContent, "Page should not have mixed content warnings");
    }
    @Test
    @DisplayName("TC7.8: Verify Registration Page Security")
    public void testRegistrationSecurity() throws InterruptedException {
        try {
            webDriver.get(baseUrl + "/registracija");
            Thread.sleep(1500);

            String currentUrl = webDriver.getCurrentUrl();
            assertTrue(currentUrl.startsWith("https://"), "Registration page must use HTTPS");
        } catch (Exception e) {
            webDriver.get(baseUrl + "/prijava");
            Thread.sleep(1000);

            try {
                WebElement registerLink = webDriver.findElement(By.linkText("Registruj se"));
                registerLink.click();
                Thread.sleep(1500);

                String currentUrl = webDriver.getCurrentUrl();
                assertTrue(currentUrl.startsWith("https://"), "Registration page must use HTTPS");
            } catch (Exception ex) {
                System.out.println("Registration page path may vary");
            }
        }
    }
    @Test
    @DisplayName("TC7.9: Verify Account Pages Security")
    public void testAccountPagesSecurity() throws InterruptedException {
        String[] accountPages = {
                "/profil",
                "/profil/orders/",
                "/kupovina"
        };
        for (String page : accountPages) {
            try {
                webDriver.get(baseUrl + page);
                Thread.sleep(1500);

                String currentUrl = webDriver.getCurrentUrl();
                assertTrue(currentUrl.startsWith("https://"), "Page " + page + " must use HTTPS");
            } catch (Exception e) {
                System.out.println("Could not access " + page + " (may require login)");
            }
        }
    }

    @Test
    @DisplayName("TC7.10: Verify Payment Page Security")
    public void testPaymentSecurity() throws InterruptedException {

        try {
            webDriver.get(baseUrl + "/checkout");
            Thread.sleep(1500);

            String currentUrl = webDriver.getCurrentUrl();
            assertTrue(currentUrl.startsWith("https://"), "Payment/checkout page must use HTTPS");
        } catch (Exception e) {
            System.out.println("Payment page requires full checkout flow");
        }
    }

    @Test
    @DisplayName("TC7.11: Verify SSL Certificate Validity")
    public void testSSLCertificate() throws InterruptedException {
        try {
            webDriver.get(baseUrl);
            Thread.sleep(1500);

            String currentUrl = webDriver.getCurrentUrl();
            assertTrue(currentUrl.startsWith("https://"), "Site should load with valid SSL");

            String pageTitle = webDriver.getTitle();
            assertFalse(pageTitle.toLowerCase().contains("certificate") ||
                            pageTitle.toLowerCase().contains("not secure"), "Page should not show certificate errors");

        } catch (Exception e) {
            fail("SSL certificate error or connection issue: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("TC7.12: Verify Secure Form Submissions")
    public void testSecureFormSubmissions() throws InterruptedException {
        webDriver.get(baseUrl + "/prijava");
        Thread.sleep(1500);

        try {
            WebElement loginForm = webDriver.findElement(By.tagName("form"));
            String formAction = loginForm.getAttribute("action");

            if (formAction != null && !formAction.isEmpty()) {
                assertTrue(formAction.startsWith("https://") || formAction.startsWith("/"), "Form action should be HTTPS or relative");
            }
        } catch (Exception e) {
            System.out.println("Could not verify form action attribute");
        }

        String currentUrl = webDriver.getCurrentUrl();
        assertTrue(currentUrl.startsWith("https://"), "Form submission page must use HTTPS");
    }
    @Test
    @DisplayName("TC7.13: Verify No Sensitive Data in URL")
    public void testNoSensitiveDataInURL() throws InterruptedException {
        webDriver.get(baseUrl + "/prijava");
        Thread.sleep(1000);

        WebElement emailField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login_email")));
        emailField.sendKeys(TEST_EMAIL);

        WebElement passwordField = webDriver.findElement(By.id("login_password"));
        passwordField.sendKeys("password");

        WebElement loginButton = webDriver.findElement(By.id("login_submit"));
        loginButton.click();
        Thread.sleep(2000);

        String currentUrl = webDriver.getCurrentUrl();

        assertFalse(currentUrl.toLowerCase().contains("password"), "URL should not contain 'password' parameter");
        assertFalse(currentUrl.contains("password"), "URL should not contain actual password");
    }

    @Test
    @DisplayName("TC7.14: Verify Protection Against Common Vulnerabilities")
    public void testCommonVulnerabilities() throws InterruptedException {
        webDriver.get(baseUrl + "/prijava");
        Thread.sleep(1500);

        WebElement passwordField = webDriver.findElement(By.id("login_password"));
        String passwordType = passwordField.getAttribute("type");
        assertEquals("password", passwordType.toLowerCase(), "Password field should have type='password'");

        WebElement emailField = webDriver.findElement(By.id("login_email"));
        emailField.sendKeys("' OR '1'='1");
        passwordField.sendKeys("' OR '1'='1");

        WebElement loginButton = webDriver.findElement(By.id("login_submit"));
        loginButton.click();
        Thread.sleep(2000);
        String currentUrl = webDriver.getCurrentUrl();
        assertTrue(currentUrl.contains("prijava"), "SQL injection should not allow login");
        webDriver.navigate().refresh();
        Thread.sleep(1000);

        emailField = webDriver.findElement(By.id("login_email"));
        emailField.sendKeys("<script>alert('XSS')</script>");

        String emailValue = emailField.getAttribute("value");
        assertFalse(webDriver.getPageSource().contains("alert('XSS')") && !emailValue.contains("<script>"), "XSS script should not execute");
    }
}

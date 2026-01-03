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
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class SessionHandlingTest {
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

    private boolean isUserLoggedIn() {
        WebElement not_logged = webDriver.findElement(By.xpath("/html/body/header/div/div[1]/div/div/div[3]/nav/ul/li[2]/a"));
        if (not_logged.getText().contains("Odjava")){
            return true;
        }
        return false;
    }

    @Test
    @DisplayName("TC11.1: Verify Session Creation on Login")
    public void testSessionCreationOnLogin() throws InterruptedException {
        webDriver.get(baseUrl);
        assertFalse(isUserLoggedIn(), "User should not be logged in initially");

        performLogin();

        assertTrue(isUserLoggedIn(), "User should be logged in after successful login");

        Set<Cookie> cookies = webDriver.manage().getCookies();
        boolean sessionCookieFound = false;
        for (Cookie cookie : cookies) {
            System.out.println("Cookie: " + cookie.getName() + " = " + cookie.getValue());
            if (cookie.getName().toLowerCase().contains("session") ||
                    cookie.getName().toLowerCase().contains("phpsessid") ||
                    cookie.getName().toLowerCase().contains("user")) {
                sessionCookieFound = true;
                System.out.println("Session cookie found: " + cookie.getName());
            }
        }

        assertTrue(cookies.size() > 0, "Should have cookies after login");
        System.out.println("Session creation test PASSED");
    }

    @Test
    @DisplayName("TC11.2: Verify Session Persistence Across Pages")
    public void testSessionPersistenceAcrossPages() throws InterruptedException {
        performLogin();
        assertTrue(isUserLoggedIn(), "User should be logged in");

        String[] pagesToVisit = {
                baseUrl + "/obuca",
                baseUrl + "/corner-muskarci",
                baseUrl + "/corner-zene",
                baseUrl
        };

        for (String page : pagesToVisit) {
            webDriver.get(page);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            Thread.sleep(1000);

            assertTrue(isUserLoggedIn(), "User should remain logged in on page: " + page);
            System.out.println("Session persisted on: " + page);
        }
    }

    @Test
    @DisplayName("TC11.3: Verify Session Maintained on Browser Refresh")
    public void testSessionOnBrowserRefresh() throws InterruptedException {
        performLogin();
        assertTrue(isUserLoggedIn(), "User should be logged in");

        for (int i = 0; i < 3; i++) {
            webDriver.navigate().refresh();
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            Thread.sleep(1500);

            assertTrue(isUserLoggedIn(), "User should remain logged in after refresh " + (i + 1));
            System.out.println("Session maintained after refresh " + (i + 1));
        }
    }
    @Test
    @DisplayName("TC11.4: Verify Session Maintained with Back/Forward Navigation")
    public void testSessionWithBackForwardNavigation() throws InterruptedException {
        performLogin();

        webDriver.get(baseUrl + "/obuca");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1000);
        assertTrue(isUserLoggedIn(), "User should be logged in on category page");

        webDriver.navigate().back();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1000);
        assertTrue(isUserLoggedIn(), "User should remain logged in after back navigation");
        System.out.println("Session maintained after back navigation");

        webDriver.navigate().forward();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1000);
        assertTrue(isUserLoggedIn(), "User should remain logged in after forward navigation");

    }
    @Test
    @DisplayName("TC11.5: Verify Session Termination on Logout")
    public void testSessionTerminationOnLogout() throws InterruptedException {
        performLogin();
        assertTrue(isUserLoggedIn(), "User should be logged in");

        Set<Cookie> cookiesBeforeLogout = webDriver.manage().getCookies();
        System.out.println("Cookies before logout: " + cookiesBeforeLogout.size());

        WebElement logoutButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("/html/body/header/div/div[1]/div/div/div[3]/nav/ul/li[2]/a")));
        logoutButton.click();
        Thread.sleep(2000);

        assertFalse(isUserLoggedIn(), "User should be logged out");

    }
    @Test
    @DisplayName("TC11.6: Verify Session Protection - Accessing Protected Pages")
    public void testSessionProtectionForProtectedPages() throws InterruptedException {
        webDriver.get(baseUrl + "/profil");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1500);

        String currentUrl = webDriver.getCurrentUrl();

        boolean redirectedToLogin = currentUrl.contains("prijava") ||
                currentUrl.contains("login") ||
                webDriver.getPageSource().contains("login_email");

        assertTrue(redirectedToLogin, "Should redirect to login when accessing protected page");
        System.out.println("Session protection test PASSED");
    }
    @Test
    @DisplayName("TC11.7: Verify Cart Persistence with Session")
    public void testCartPersistenceWithSession() throws InterruptedException {
        performLogin();
        webDriver.get(baseUrl);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1500);

        WebElement product = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("/html/body/main/div/div[6]/div/div/div[3]/div[1]/div[2]/div[1]/div/div/div[2]")
        ));
        product.click();
        Thread.sleep(500);

        WebElement sizeOption = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("/html/body/main/div[3]/div[1]/div/div/div[2]/div/div[7]/ul/li[1]")));
        sizeOption.click();
        Thread.sleep(300);

        WebElement addToCartButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("/html/body/main/div[3]/div[1]/div/div/div[2]/div/div[10]/div[4]/button")));
        addToCartButton.click();
        Thread.sleep(2000);

        WebElement cartCounter = webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[1]/a/div/div"));
        String cartCount = cartCounter.getText();
        assertFalse(cartCount.isEmpty(), "Cart should have items");

        webDriver.get(baseUrl + "/obuca");
        Thread.sleep(1500);

        cartCounter = webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[1]/a/div/div"));
        String cartCountAfterNav = cartCounter.getText();
        assertEquals(cartCount, cartCountAfterNav, "Cart should persist across navigation");
    }
    @Test
    @DisplayName("TC11.10: Verify Session with Guest Cart Transfer")
    public void testGuestCartTransferOnLogin() throws InterruptedException {
        webDriver.get(baseUrl);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1500);

        WebElement product = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("/html/body/main/div/div[6]/div/div/div[3]/div[1]/div[2]/div[1]/div/div/div[2]")));
        product.click();
        Thread.sleep(500);

        WebElement sizeOption = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("/html/body/main/div[3]/div[1]/div/div/div[2]/div/div[7]/ul/li[1]")));
        sizeOption.click();
        Thread.sleep(300);

        WebElement addToCartButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("/html/body/main/div[3]/div[1]/div/div/div[2]/div/div[10]/div[4]/button")));
        addToCartButton.click();
        Thread.sleep(2000);

        String guestCartCount = "";
        WebElement cartCounter = webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[1]/a/div/div"));
        guestCartCount = cartCounter.getText();
        System.out.println(guestCartCount);
        performLogin();
        Thread.sleep(1500);

        WebElement cartCounterAfterLogin = webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[1]/a/div/div"));
        String loggedInCartCount = cartCounterAfterLogin.getText();
        assertFalse(loggedInCartCount.isEmpty(), "Cart should have items after login");
    }
}

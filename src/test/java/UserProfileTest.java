import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserProfileTest {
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

    private void performLogin() throws InterruptedException {
        Thread.sleep(400);
        webDriver.get(baseUrl + "/prijava");
        Thread.sleep(1000);

        WebElement emailField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login_email")));
        emailField.sendKeys("bekirnokic633@gmail.com");
        Thread.sleep(500);

        WebElement passwordField = webDriver.findElement(By.id("login_password"));
        passwordField.sendKeys("password");
        Thread.sleep(500);

        WebElement loginButton = webDriver.findElement(By.id("login_submit"));
        loginButton.click();
        Thread.sleep(2000);
        webDriver.findElement(By.xpath("/html/body/header/div/div[1]/div/div/div[3]/nav/ul/li[1]/a")).click();
    }

    @Test
    @DisplayName("TC14.1 Verify logged-in user can access profile page")
    public void loginProfilePage()throws InterruptedException{
        performLogin();

        assertTrue(webDriver.findElement(By.xpath("/html/body/main/div[2]/div[1]/div[1]/div/div/div[1]")).isDisplayed());
    }

    @Test
    @DisplayName("TC14.2: Display Personal Information")
    public void testPersonalInformationDisplayed()throws InterruptedException {
        performLogin();

        String pageText = webDriver.getPageSource();

        assertTrue(pageText.contains("Email"));
        assertTrue(pageText.contains("Telefon"));
        assertTrue(pageText.contains("Adresa"));
        assertTrue(pageText.contains("Lični podaci"));
    }



    @Test
    @DisplayName("TC14.3: Change Personal Information")
    public void changeInformationTest()throws InterruptedException{
        performLogin();
        webDriver.findElement(By.xpath("/html/body/main/div[2]/div[2]/div[1]/nav/ul/li[2]/a")).click();
        Thread.sleep(1000);
        webDriver.findElement(By.id("profile_firstname")).click();
        webDriver.findElement(By.id("profile_firstname")).clear();
        webDriver.findElement(By.id("profile_firstname")).sendKeys("Bekir Novi");

        webDriver.findElement(By.id("profile_lastname")).clear();
        webDriver.findElement(By.id("profile_lastname")).sendKeys("Nokic Novi");

        webDriver.findElement(By.xpath("/html/body/main/div[2]/div[2]/div[2]/div/div/div/div/form/button")).click();
        assertTrue(webDriver.findElement(By.xpath("/html/body/main/div[2]/div[2]/div[2]/div/div/div/div/form/div[2]")).getText().contains("Uspješno ste izmijenili svoje podatke"));

    }

    @Test
    @DisplayName("TC14.4: Verify Wishlist Access from Profile")
    public void WishlistAccessFromProfile() throws InterruptedException {
        performLogin();

        webDriver.findElement(By.xpath("/html/body/main/div[2]/div[2]/div[2]/div/div/div/div[1]/div/div[1]/a/div[1]/i")).click();

        assertTrue(webDriver.getCurrentUrl().contains("https://www.sportvision.me/omiljeno/product"), "Should be redirected to whishlist page" );

    }

    @Test
    @DisplayName("TC14.5 Wishlist icon count matches wishlist page items")
    void wishlistCountConsistency()throws InterruptedException {
        performLogin();

        WebElement wishlistBadge = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("/html/body/main/div[2]/div[2]/div[2]/div/div/div/div[1]/div/div[1]/a/div[1]/div")));

        int badgeCount = Integer.parseInt(wishlistBadge.getText());

        wishlistBadge.click();

        int wishlistItems = webDriver.findElements(By.cssSelector(".product-item")).size();

        assertEquals(badgeCount, wishlistItems, "Wishlist badge count must match actual wishlist items");
    }

    @Test
    @DisplayName("TC14.6 Unauthorized access to profile redirects to login")
    void profileRequiresAuthentication() {
        webDriver.get(baseUrl + "/profil");

        wait.until(ExpectedConditions.urlContains("prijava"));

        assertTrue(webDriver.getCurrentUrl().contains("prijava"),
                "Unauthenticated user should be redirected to login page");
    }
}

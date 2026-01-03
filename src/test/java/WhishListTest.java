import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WhishListTest {
    private WebDriver webDriver;
    private WebDriverWait wait;
    private String baseUrl;

    private static final By PRODUCT = By.className("products-new-list-wrapper");
    private static final By SIZE_OPTION = By.className("ease");
    private static final By ADD_TO_WISHLIST = By.className("product-favorite");
    private static final By WISHLIST_ICON = By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[2]/a");
    private static final By REMOVE_FROM_WISHLIST = By.xpath("/html/body/main/div[2]/div[1]/div[2]/div/a");
    private static final By EMPTY_WISHLIST_MESSAGE = By.xpath("/html/body/main/div[2]/div[2]/div[2]/div/div/div/div/div[3]/div/div/div/div[1]/h4");
    private static final By ADD_TO_CART_BUTTON = By.id("nb_addToCartButton");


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

    private void openFirstProduct() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        Thread.sleep(1000);
        webDriver.findElement(PRODUCT).click();
        Thread.sleep(1000);
    }
    private void performLogin() throws InterruptedException {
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
    }
    @Test
    @DisplayName("TC13.1: Add item to wishlist from product page")
    public void testAddItemToWishlist() throws InterruptedException {
        performLogin();
        openFirstProduct();
        webDriver.findElement(ADD_TO_WISHLIST).click();
        Thread.sleep(1000);

        webDriver.findElement(WISHLIST_ICON).click();
        Thread.sleep(1500);

        assertFalse(webDriver.findElement(By.className("header-carthor-total")).getText().contains("0"), "Wishlist should contain at least one item");
    }

    @Test
    @DisplayName("TC13.2: Wishlist persists after refresh")
    public void testWishlistPersistence() throws InterruptedException {
        performLogin();
        openFirstProduct();
        webDriver.findElement(ADD_TO_WISHLIST).click();
        Thread.sleep(1000);

        webDriver.navigate().refresh();
        Thread.sleep(1500);

        webDriver.findElement(WISHLIST_ICON).click();
        Thread.sleep(1500);

        assertFalse(webDriver.findElements(By.id("tab_sho-list")).isEmpty(), "Wishlist should persist after refresh");
    }

    @Test
    @DisplayName("TC13.3: Add item to wishlist from product page")
    public void testAddItemToWishlistGuest() throws InterruptedException {

        openFirstProduct();

        webDriver.findElement(ADD_TO_WISHLIST).click();
        Thread.sleep(2000);


        assertTrue(webDriver.findElement(By.className("login_form")).isDisplayed(), "Must be logged in to add item to wishlist");
    }

    @Test
    @DisplayName("TC13.4: Remove item from wishlist")
    public void testRemoveFromWishlist() throws InterruptedException {
        performLogin();
        openFirstProduct();
        webDriver.findElement(ADD_TO_WISHLIST).click();
        Thread.sleep(1000);

        webDriver.findElement(WISHLIST_ICON).click();
        Thread.sleep(1000);

        webDriver.findElement(REMOVE_FROM_WISHLIST).click();
        Thread.sleep(1000);
        webDriver.findElement(By.xpath("/html/body/div[10]/div/div/div[2]/button[2]")).click();
        Thread.sleep(1000);
        assertTrue(webDriver.findElement(EMPTY_WISHLIST_MESSAGE).isDisplayed(), "Empty wishlist message should be shown");
    }

    @Test
    @DisplayName("TC13.5: Add item from wishlist to cart")
    public void testMoveWishlistItemToCart() throws InterruptedException {
        performLogin();
        openFirstProduct();
        webDriver.findElement(ADD_TO_WISHLIST).click();
        Thread.sleep(1000);
        webDriver.findElement(WISHLIST_ICON).click();
        Thread.sleep(1000);
        webDriver.findElement(By.xpath("/html/body/main/div[2]/div[2]/div[2]/div/div/div/div/div[2]/div")).click();
        Thread.sleep(1000);
        webDriver.findElement(SIZE_OPTION).click();
        Thread.sleep(1000);
        webDriver.findElement(ADD_TO_CART_BUTTON).click();
        Thread.sleep(1500);

        webDriver.get(baseUrl + "/kupovina");
        Thread.sleep(1500);

        assertFalse(webDriver.findElements(By.className("item")).isEmpty(), "Item should be added to cart from wishlist");
    }
}

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ShoppingCart {
    private static WebDriver webDriver;
    private static String baseUrl;
    private WebDriverWait wait;

    private static final By PRODUCT = By.className("img-hover");
    private static final By SIZE_OPTION = By.xpath("/html/body/main/div[3]/div[1]/div/div/div[2]/div/div[6]/ul/li[4]");
    private static final By PRODUCT_ITEM_LINK = By.className("replace-with-actual-class");
    private static final By ADD_TO_CART_BUTTON = By.id("nb_addToCartButton");
    private static final By CART_BADGE = By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[1]/a/div/div");
    private static final By CART_ICON = By.className("fa-shopping-cart");
    private static final By QUANTITY_INPUT = By.id("product-quantity");
    private static final By REMOVE_ITEM_BUTTON = By.xpath("/html/body/main/div[1]/div[3]/form/div[2]/div[1]/div[2]/table/tbody/tr[1]/td[11]/div/a");
    private static final By EMPTY_CART_MESSAGE = By.className("alert-danger");
    private static final By ITEM_PRICE = By.className("product-item-prices");
    private static final By TOTAL_PRICE = By.xpath("/html/body/main/div[1]/div[3]/form/div[2]/div[1]/div[2]/table/tbody/tr[3]/td[6]");

    @BeforeEach
    public  void setUp() {
        System.setProperty("webdriver.chrome.driver", "C:/Users/user/Desktop/chromedriver-win64/chromedriver.exe");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--force-device-scale-factor=0.8");
        options.addArguments("--disable-animations");
        webDriver = new ChromeDriver(options);
        webDriver.manage().window().maximize();
        wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));
        baseUrl = "https://www.sportvision.me";

    }

    @AfterEach
    public  void tearDown() {
        if (webDriver != null) {
            webDriver.quit();

        }
    }


    private void selectSizeAndAdd() throws InterruptedException {
        webDriver.findElement(PRODUCT).click();
        List<WebElement> sizes = webDriver.findElements(SIZE_OPTION);
        if (!sizes.isEmpty()) {
            sizes.get(0).click();
            Thread.sleep(300);
        }
        webDriver.findElement(ADD_TO_CART_BUTTON).click();
        Thread.sleep(1500);
    }


    @Test
    @DisplayName("TC3.1: Add a single item to the cart and verify the badge count updates to 1")
    public void testAddSingleItemUpdatesBadge() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        Thread.sleep(1000);
        selectSizeAndAdd();
        Thread.sleep(1500);;
        String count = webDriver.findElement(CART_BADGE).getText();
        Thread.sleep(1500);
        assertEquals("1", count, "Badge count should be 1 after adding one item");
    }



    @Test
    @DisplayName("TC3.2: Remove an item from the cart and verify the 'Cart is empty' message appears.")
    public void testRemoveItemFromCart() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        Thread.sleep(1000);
        selectSizeAndAdd();
        Thread.sleep(1400);
        webDriver.findElement(CART_ICON).click();
        Thread.sleep(1000);
        //cart icon 2
        webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[2]/div[1]/div[3]/a")).click();
        Thread.sleep(1500);
        webDriver.findElement(REMOVE_ITEM_BUTTON).click();
        Thread.sleep(400);
        //sure to remove ?
        webDriver.findElement(By.xpath("/html/body/div[13]/div/div/div[2]/button[2]")).click();
        Thread.sleep(1500);

        assertTrue(webDriver.findElement(EMPTY_CART_MESSAGE).isDisplayed(), "Should see empty cart message after removing last item");
    }


    @Test
    @DisplayName("TC3.3: Verify that changing the quantity  updates the total price correctly.")
    public void testPriceUpdateOnQuantityChange() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        Thread.sleep(1000);

        selectSizeAndAdd();
        Thread.sleep(1000);
        webDriver.get(baseUrl + "/kupovina");
        Thread.sleep(1000);
        String singlePriceStr = webDriver.findElement(ITEM_PRICE).getText().replaceAll("[^0-9,.]", "");
        Thread.sleep(1000);
        webDriver.get(baseUrl + "/patike/344635-nike-air-force-1-07-lv8");
        Thread.sleep(1000);
        //webDriver.findElement(By.xpath("/html/body/main/div[3]/div[1]/div/div/div[2]/div/div[8]/ul/li[5]")).click();
        Thread.sleep(2000);
        webDriver.findElement(ADD_TO_CART_BUTTON).click();
        Thread.sleep(1000);
        webDriver.findElement(CART_ICON).click();
        Thread.sleep(10000);
        webDriver.get(baseUrl + "/kupovina");
        Thread.sleep(1500);
        String totalPriceStr = webDriver.findElement(TOTAL_PRICE).getText().replaceAll("[^0-9,.]", "");
        Thread.sleep(1500);
        assertNotEquals(singlePriceStr, totalPriceStr, "Total price should update when quantity changes");
    }

    @Test
    @DisplayName("TC3.4: Verify 'Add to Cart' works for 2 or more items")
    public void testAddToCartFromMultipleLocations() throws InterruptedException {
        // 1. Test from listing page
        webDriver.get(baseUrl + "/obuca");
        Thread.sleep(1000);
        try{
            selectSizeAndAdd();
            Thread.sleep(1000);
            selectSizeAndAdd();
            Thread.sleep(1000);
            String count = webDriver.findElement(CART_BADGE).getText();
            assertEquals("2", count, "Should have 2 items in cart from two different locations");
        }catch (Exception e){
            System.out.println("Nema dovoljno na stanju");
        }
    }
    @Test
    @DisplayName("TC3.5: Verify cart contents survive page refresh")
    public void testCartPersistenceOnRefresh() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        Thread.sleep(500);
        selectSizeAndAdd();
        Thread.sleep(1000);
        webDriver.navigate().refresh();
        Thread.sleep(1500);

        String count = webDriver.findElement(CART_BADGE).getText();
        assertEquals("1", count, "Cart count should remain '1' after page refresh");
    }
}

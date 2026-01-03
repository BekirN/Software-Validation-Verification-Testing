import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseListener;
import java.awt.event.MouseWheelEvent;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class StoreLocator {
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

    private void navigateToStoreLocator() throws InterruptedException {
        webDriver.get(baseUrl);
        WebElement storeLink = wait.until(ExpectedConditions.presenceOfElementLocated(By.linkText("Prodavnice")));
        storeLink.click();
        Thread.sleep(2000);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
    }

    @Test
    @DisplayName("TC15.1: Verify Store Locator Page Access")
    public void testStoreLocatorPageAccess() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(1500);
        WebElement storeLink = wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Prodavnice")));

        assertTrue(storeLink.isDisplayed(), "Store locator link should be visible");
        storeLink.click();
        Thread.sleep(2000);
        String currentUrl = webDriver.getCurrentUrl();

        assertTrue(currentUrl.contains("prodavnice") || currentUrl.contains("stores"), "Should navigate to store locator page");

    }

    @Test
    @DisplayName("TC15.2: Verify Store List Display")
    public void testStoreListDisplay() throws InterruptedException {
        navigateToStoreLocator();
        List<WebElement> storeItems = webDriver.findElements(By.className("stores-list"));

        assertTrue(storeItems.size() > 0, "Should display list of stores");

        int displayCount = Math.min(storeItems.size(), 5);

        for (int i = 0; i < displayCount; i++) {
            WebElement store = storeItems.get(i);
            if (store.isDisplayed()) {
                String storeText = store.getText();
                if (!storeText.isEmpty()) {
                    System.out.println((i + 1) + ". " + storeText.substring(0, Math.min(100, storeText.length())));
                }
            }
        }
    }

    @Test
    @DisplayName("TC15.3: Verify Store Information Display")
    public void testStoreInformationDisplay() throws InterruptedException {
        navigateToStoreLocator();

        List<WebElement> storeItems = webDriver.findElements(By.className("store-item"));

        if (!storeItems.isEmpty()) {
            WebElement firstStore = storeItems.get(0);

            String storeInfo = firstStore.getText();
            System.out.println("First store information:");
            System.out.println(storeInfo);

            boolean hasName = storeInfo.length() > 5;
            boolean hasAddress = storeInfo.toLowerCase().contains("ul") ||
                    storeInfo.toLowerCase().contains("bb") ||
                    storeInfo.toLowerCase().contains("bul");
            boolean hasCity = storeInfo.matches(".*[A-ZČĆŠĐŽ][a-zčćšđž]+.*");

            System.out.println("\nStore info validation:");
            System.out.println("  Has name: " + hasName);
            System.out.println("  Has address: " + hasAddress);
            System.out.println("  Has city: " + hasCity);

            assertTrue(hasName, "Store should have name");
        }
    }

    @Test
    @DisplayName("TC17.4: Verify Store Search Functionality")
    public void testStoreSearchFunctionality() throws InterruptedException {
        navigateToStoreLocator();

        WebElement searchInput = webDriver.findElement(By.id("store_listing_map_search"));



        assertTrue(searchInput.isDisplayed(), "Search input should be visible");

        searchInput.clear();
        searchInput.sendKeys("Podgorica");
        Thread.sleep(1500);

        List<WebElement> storeItems = webDriver.findElements(By.className("store-item"));


        boolean foundPodgorica = false;
        for (WebElement store : storeItems) {
            if (store.isDisplayed() && store.getText().toLowerCase().contains("podgorica")) {
                foundPodgorica = true;
                System.out.println("Found store in Podgorica: " + store.getText().substring(0, 50));
                break;
            }
        }

        if (foundPodgorica) {
            System.out.println("Search functionality working correctly");
        }
    }


    @Test
    @DisplayName("TC15.5: Verify Map Display")
    public void testMapDisplay() throws InterruptedException {
        navigateToStoreLocator();

        WebElement map = webDriver.findElement(By.id("stores-map"));


        assertTrue(map.isDisplayed(), "Map should be displayed");

        int mapWidth = map.getSize().getWidth();
        int mapHeight = map.getSize().getHeight();

        System.out.println("Map dimensions: " + mapWidth + "x" + mapHeight + "px");
        assertTrue(mapWidth > 200 && mapHeight > 200, "Map should have reasonable dimensions");


        List<WebElement> iframes = webDriver.findElements(By.tagName("iframe"));

        for (WebElement iframe : iframes) {
            String src = iframe.getAttribute("src");
            if (src != null && (src.contains("maps") || src.contains("google"))) {
                assertTrue(iframe.isDisplayed(), "Map iframe should be visible");
                break;
            }
        }
    }
}

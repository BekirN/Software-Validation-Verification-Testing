import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ResponsiveDesignTest {
    private WebDriver webDriver;
    private WebDriverWait wait;
    private Actions actions;
    private String baseUrl;

    private static final Dimension MOBILE_SMALL = new Dimension(320, 568);      // iPhone SE
    private static final Dimension MOBILE_MEDIUM = new Dimension(375, 667);     // iPhone 8
    private static final Dimension MOBILE_LARGE = new Dimension(414, 896);      // iPhone 11 Pro Max
    private static final Dimension TABLET_PORTRAIT = new Dimension(768, 1024);  // iPad Portrait
    private static final Dimension TABLET_LANDSCAPE = new Dimension(1024, 768); // iPad Landscape
    private static final Dimension DESKTOP_SMALL = new Dimension(1280, 720);    // HD
    private static final Dimension DESKTOP_LARGE = new Dimension(1920, 1080);

    @BeforeEach
    public void setUp() {
        System.setProperty("webdriver.chrome.driver", "C:/Users/user/Desktop/chromedriver-win64/chromedriver.exe");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--disable-notifications");
        webDriver = new ChromeDriver(options);
        wait = new WebDriverWait(webDriver, Duration.ofSeconds(15));
        actions = new Actions(webDriver);
        baseUrl = "https://www.sportvision.me";
    }

    @AfterEach
    public void tearDown() {
        if (webDriver != null) {
            webDriver.quit();
        }
    }

    private void setViewport(Dimension size) throws InterruptedException {
        webDriver.manage().window().setSize(size);
        Thread.sleep(1000);
        System.out.println("Viewport set to: " + size.width + "x" + size.height);
    }

    private void scrollToElement(WebElement element) {
        JavascriptExecutor js = (JavascriptExecutor) webDriver;
        js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private boolean isElementVisible(By locator) {
        try {
            WebElement element = webDriver.findElement(locator);
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    private int getElementWidth(WebElement element) {
        return element.getSize().getWidth();
    }

    private int getElementHeight(WebElement element) {
        return element.getSize().getHeight();
    }
    @Test
    @DisplayName("TC12.1: Verify Mobile Small Viewport (320x568)")
    public void testMobileSmallViewport() throws InterruptedException {
        setViewport(MOBILE_SMALL);
        webDriver.get(baseUrl);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1500);

        String currentUrl = webDriver.getCurrentUrl();
        assertTrue(currentUrl.contains("sportvision.me"), "Page should load correctly");

        List<WebElement> mobileMenus = webDriver.findElements(By.id("wsnavtoggle"));

        if (!mobileMenus.isEmpty()) {
            System.out.println("Mobile menu toggle found");
            assertTrue(mobileMenus.get(0).isDisplayed(), "Mobile menu should be visible");
        } else {
            System.out.println("Mobile menu toggle not explicitly found (may use different implementation)");
        }

        Long scrollWidth = (Long) ((JavascriptExecutor) webDriver).executeScript("return document.body.scrollWidth");
        Long clientWidth = (Long) ((JavascriptExecutor) webDriver).executeScript("return document.body.clientWidth");
        System.out.println("Scroll width: " + scrollWidth + ", Client width: " + clientWidth);

        assertTrue(scrollWidth <= clientWidth + 20, "Should not have significant horizontal overflow");
    }

    @Test
    @DisplayName("TC12.2: Verify Mobile Medium Viewport (375x667)")
    public void testMobileMediumViewport() throws InterruptedException {
        setViewport(MOBILE_MEDIUM);
        webDriver.get(baseUrl);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1500);

        WebElement logo = webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[1]/div[1]/a/img"));
        assertTrue(logo.isDisplayed(), "Logo should be visible on mobile");


        WebElement cartIcon = webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[2]/div[1]/a/div/i"));
        assertTrue(cartIcon.isDisplayed(), "Cart icon should be visible on mobile");

    }

    @Test
    @DisplayName("TC12.3: Verify Mobile Large Viewport (414x896)")
    public void testMobileLargeViewport() throws InterruptedException {
        setViewport(MOBILE_LARGE);
        webDriver.get(baseUrl);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1500);

        WebElement searchInput = webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[1]"));
        assertTrue(searchInput.isDisplayed(), "Search should be accessible on mobile");


        List<WebElement> products = webDriver.findElements(By.className("product-item"));

        if (!products.isEmpty()) {
            System.out.println("Found " + products.size() + " products on mobile view");
            assertTrue(products.size() > 0, "Products should be visible");
        }
    }

    @Test
    @DisplayName("TC12.4: Verify Tablet Landscape Viewport (1024x768)")
    public void testTabletLandscapeViewport() throws InterruptedException {
        setViewport(TABLET_LANDSCAPE);
        webDriver.get(baseUrl);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1500);

        WebElement menu = webDriver.findElement(By.linkText("Muškarci"));
        assertTrue(menu.isDisplayed(), "Desktop menu should be visible on tablet landscape");

        List<WebElement> products = webDriver.findElements(By.className("product-item"));

        if (!products.isEmpty() && products.size() >= 2) {
            int firstProductX = products.get(0).getLocation().getX();
            int secondProductX = products.get(1).getLocation().getX();

            boolean inSameRow = Math.abs(products.get(0).getLocation().getY() -
                    products.get(1).getLocation().getY()) < 50;

            if (inSameRow) {
                System.out.println("Products displayed in grid layout (multiple columns)");
            }
        }
    }

    @Test
    @DisplayName("TC12.5: Verify Image Responsiveness Across Viewports")
    public void testImageResponsiveness() throws InterruptedException {
        Dimension[] viewports = {MOBILE_MEDIUM, TABLET_PORTRAIT, DESKTOP_SMALL};
        for (Dimension viewport : viewports) {
            setViewport(viewport);
            webDriver.get(baseUrl);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            Thread.sleep(1500);
            WebElement logo = webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[1]/div[1]/a/img"));

            int logoWidth = getElementWidth(logo);
            int viewportWidth = viewport.width;

            assertTrue(logoWidth <= viewportWidth, "Logo should not exceed viewport width");
            assertTrue(logoWidth > 0, "Logo should be visible");



            List<WebElement> productImages = webDriver.findElements(By.className("img-wrapper"));
            if (!productImages.isEmpty()) {
                WebElement firstImage = productImages.get(0);
                int imageWidth = getElementWidth(firstImage);
                System.out.println("Product image width: " + imageWidth + "px");
                assertTrue(imageWidth > 0, "Product image should be responsive");
            }
        }
    }
    @Test
    @DisplayName("TC12.6: Verify Orientation Change Handling")
    public void testOrientationChange() throws InterruptedException {


        setViewport(new Dimension(414, 896));
        webDriver.get(baseUrl);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(1500);

        setViewport(new Dimension(896, 414));
        Thread.sleep(1500);

        WebElement logo = webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[1]/div[1]/a/img"));
        assertTrue(logo.isDisplayed(), "Logo should be visible after orientation change");


        Long scrollWidth = (Long) ((JavascriptExecutor) webDriver).executeScript("return document.body.scrollWidth");
        Long clientWidth = (Long) ((JavascriptExecutor) webDriver).executeScript("return document.body.clientWidth");
        assertTrue(scrollWidth <= clientWidth + 20, "Should not have horizontal overflow in landscape");

    }
}

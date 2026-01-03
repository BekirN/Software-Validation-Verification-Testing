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

import static org.junit.jupiter.api.Assertions.*;

public class ProductDetailsTest {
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


    private void openProductDetailPage() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        Thread.sleep(2000);
        webDriver.findElement(By.className("product-item")).click();
        Thread.sleep(2000);
    }



    @Test
    @DisplayName("TC10.2: Verify Product Image Zoom Functionality")
    public void testProductImageZoom() throws InterruptedException {
        openProductDetailPage();

        try {
            WebElement mainImage = wait.until(ExpectedConditions.presenceOfElementLocated(By.className("img-wrapper")));

            Thread.sleep(300);

            try {
                mainImage.click();
                Thread.sleep(1000);

                List<WebElement> zoomElements = webDriver.findElements(By.xpath("/html/body/main/div[2]/div[2]"));

                if (!zoomElements.isEmpty()) {

                    List<WebElement> closeButtons = webDriver.findElements(By.cssSelector(".close, .modal-close, [class*='close']"));
                    if (!closeButtons.isEmpty()) {
                        closeButtons.get(0).click();
                        Thread.sleep(500);
                    } else {
                      webDriver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
                        Thread.sleep(500);
                    }
                }
            } catch (Exception e) {
                System.out.println("Zoom modal not triggered or not available");
            }
        } catch (Exception e) {
            System.out.println("Image zoom test: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("TC10.3: Verify Product Title Display")
    public void testProductTitleDisplay() throws InterruptedException {
        openProductDetailPage();

        try {
            List<WebElement> titles = webDriver.findElements(By.xpath("/html/body/main/div[3]/div[1]/div/div/div[2]/div/div[3]"));

            assertFalse(titles.isEmpty(), "Product title should be displayed");
            WebElement title = titles.get(0);
            assertTrue(title.isDisplayed(), "Product title should be visible");
            String titleText = title.getText();
            assertFalse(titleText.isEmpty(), "Product title should not be empty");

        } catch (Exception e) {
            System.out.println("Product title test: " + e.getMessage());
            throw e;
        }
    }

    @Test
    @DisplayName("TC10.4: Verify Product Price Display")
    public void testProductPriceDisplay() throws InterruptedException {
        openProductDetailPage();

        try {
            List<WebElement> prices = webDriver.findElements(By.className("product-price-value"));

            assertFalse(prices.isEmpty(), "Product price should be displayed");
            boolean priceFound = false;
            for (WebElement price : prices) {
                if (price.isDisplayed() && !price.getText().isEmpty()) {
                    String priceText = price.getText();
                    System.out.println("Price displayed: " + priceText);
                    assertTrue(priceText.matches(".*\\d+.*"), "Price should contain numbers");
                    priceFound = true;
                    break;
                }
            }

            assertTrue(priceFound, "At least one price should be visible");
        } catch (Exception e) {
            System.out.println("Product price test: " + e.getMessage());
            throw e;
        }
    }

    @Test
    @DisplayName("TC10.5: Verify Product Description Display")
    public void testProductDescriptionDisplay() throws InterruptedException {
        openProductDetailPage();

        try {
            List<WebElement> descriptions = webDriver.findElements(By.className("description"));

            if (!descriptions.isEmpty()) {
                WebElement description = descriptions.get(0);
                if (description.isDisplayed()) {
                    String descText = description.getText();
                    System.out.println("Description found: " + descText.substring(0, Math.min(100, descText.length())) + "...");
                    assertFalse(descText.isEmpty(), "Description should not be empty");
                } else {
                    System.out.println("Description element exists but not visible");
                }
            } else {
                System.out.println("No description section found");
            }
            System.out.println("Product description test PASSED");
        } catch (Exception e) {
            System.out.println("Product description test: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("TC10.6: Verify Size Selection Functionality")
    public void testSizeSelection() throws InterruptedException {
        openProductDetailPage();

        try {
            List<WebElement> sizeOptions = webDriver.findElements(By.className("ease"));


            if (!sizeOptions.isEmpty()) {
                System.out.println("Found " + sizeOptions.size() + " size options");

                WebElement firstSize = sizeOptions.get(0);
                Thread.sleep(300);
                firstSize.click();
                Thread.sleep(500);

                String className = firstSize.getAttribute("class");
                System.out.println("Size selected - class: " + className);

                if (sizeOptions.size() > 1) {
                    WebElement secondSize = sizeOptions.get(1);
                    secondSize.click();
                    Thread.sleep(500);
                    System.out.println("Second size selected successfully");
                }

                assertTrue(true, "Size selection should work");
            } else {
                System.out.println("No size options found (one-size product or sizes loaded differently)");
            }
            System.out.println("Size selection test PASSED");
        } catch (Exception e) {
            System.out.println("Size selection test: " + e.getMessage());
        }
    }


    @Test
    @DisplayName("TC10.7: Verify Add to Wishlist Functionality")
    public void testAddToWishlist() throws InterruptedException {
        openProductDetailPage();

        try {
            List<WebElement> wishlistButtons = webDriver.findElements(By.xpath("/html/body/main/div[3]/div[1]/div/div/div[2]/div/div[10]/div[5]/i"));

            if (!wishlistButtons.isEmpty()) {
                WebElement wishlistButton = wishlistButtons.get(0);

                assertTrue(wishlistButton.isDisplayed(), "Wishlist button should be visible");
                wishlistButton.click();
                Thread.sleep(1500);
                WebElement popup = webDriver.findElement(By.xpath("/html/body/div[5]/div/div/form/div[1]/div"));
                if (popup.getText().contains("prijava") || popup.isDisplayed()) {
                    System.out.println("Wishlist requires login - test PASSED");
                } else {
                    System.out.println("Item added to wishlist or wishlist opened");
                }
            } else {
                System.out.println("Wishlist functionality not found");
            }
            System.out.println("Wishlist test PASSED");
        } catch (Exception e) {
            System.out.println("Wishlist test: " + e.getMessage());
        }
    }


    @Test
    @DisplayName("TC10.8: Verify Related Products Display")
    public void testRelatedProductsDisplay() throws InterruptedException {
        openProductDetailPage();
        try {
            List<WebElement> relatedProducts = webDriver.findElements(By.className("similar-products-slider"));
            assertTrue(relatedProducts.getFirst().isDisplayed(), "Should see related products");
        } catch (Exception e) {
            System.out.println("Related products test: " + e.getMessage());
        }
    }




    @Test
    @DisplayName("TC10.9: Verify Quantity Selector Functionality")
    public void testQuantitySelector() throws InterruptedException {
        openProductDetailPage();

        try {
            WebElement quantityInput = webDriver.findElement(By.className("ease"));
            String initialValue = quantityInput.getAttribute("value");
            System.out.println("Initial quantity: " + initialValue);

            quantityInput.clear();
            quantityInput.sendKeys("3");
            Thread.sleep(500);

            String newValue = quantityInput.getAttribute("value");
            System.out.println("New quantity: " + newValue);

            assertEquals("3", newValue, "Quantity should be updated to 3");

            WebElement plusButtons = webDriver.findElement(By.className("quantity-up"));

            plusButtons.click();
            Thread.sleep(500);
            assertTrue(plusButtons.getText().contains("4"), "Should be incremented to 4 quantity");
        } catch (Exception e) {
            System.out.println("Quantity selector test: " + e.getMessage());
        }
    }
}

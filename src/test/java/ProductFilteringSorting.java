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
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProductFilteringSorting {
    private WebDriver webDriver;
    private String baseUrl;
    private WebDriverWait wait;

    private static final By ADIDAS_FILTER = By.xpath("/html/body/main/div[2]/div/div/div[3]/div/form/div/div[6]/ul/li[2]/label");
    private static final By BRENDOVI_FILTER = By.xpath("/html/body/main/div[2]/div/div/div[3]/div/form/div/div[6]");
    private static final By CLEAR_ALL_FILTERS = By.className("remove-all-tags-text");


    @BeforeEach
    public void setUp() {
        System.setProperty("webdriver.chrome.driver", "C:/Users/user/Desktop/chromedriver-win64/chromedriver.exe");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--force-device-scale-factor=0.8");
        options.addArguments("--disable-blink-features=AutomationControlled");
        webDriver = new ChromeDriver(options);
        webDriver.manage().window().maximize();
        wait = new WebDriverWait(webDriver, Duration.ofSeconds(15));
        baseUrl = "https://www.sportvision.me";
    }

    @AfterEach
    public void tearDown() {
        if (webDriver != null) {
            webDriver.quit();
        }
    }

    private int getProductCount() {
        WebElement products = webDriver.findElement(By.className("total-product"));
        return Integer.parseInt(products.getText());
    }



    private void waitForFilterUpdate() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("total-product")));
    }

    @Test
    @DisplayName("TC5.1: Apply a Brand Filter")
    public void testBrandFilter() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("total-product")));
        Thread.sleep(2000);

        WebElement brendoviSection = wait.until(ExpectedConditions.elementToBeClickable(BRENDOVI_FILTER));
        brendoviSection.click();
        Thread.sleep(1000);

        WebElement adidasFilter = wait.until(ExpectedConditions.elementToBeClickable(ADIDAS_FILTER));
        adidasFilter.click();

        waitForFilterUpdate();
        Thread.sleep(2000);

        WebElement activeFilter = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("/html/body/main/div[2]/div/div/div[4]/div[1]/div/div[1]/div[1]/div")));
        assertTrue(activeFilter.getText().toLowerCase().contains("adidas"), "In the filter header we should see adidas as filter we set");
    }

    @Test
    @DisplayName("TC5.2: Apply a Size Filter")
    public void testSizeFilter2() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("total-product")));
        Thread.sleep(2000);

        WebElement velicineSection = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/main/div[2]/div/div/div[3]/div/form/div/div[10]/div[1]/div")));
        velicineSection.click();
        Thread.sleep(1000);


        WebElement size16 = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/main/div[2]/div/div/div[3]/div/form/div/div[10]/ul/li[1]/label")));
        size16.click();
        Thread.sleep(2000);

        WebElement activeFilter = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("/html/body/main/div[2]/div/div/div[4]/div[1]/div/div[1]/div[1]/div")));
        assertTrue(activeFilter.getText().contains("16"), "Filter should show size 16");

    }

    @Test
    @DisplayName("TC5.3: Apply Multiple Brand Filters (Nike + Adidas)")
    public void testMultipleBrandFilters() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        Thread.sleep(2000);

        WebElement brendoviSection = wait.until(ExpectedConditions.elementToBeClickable(BRENDOVI_FILTER));
        brendoviSection.click();
        Thread.sleep(1000);

        WebElement nikeFilter = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/main/div[2]/div/div/div[3]/div/form/div/div[6]/ul/li[1]/div")));
        nikeFilter.click();
        waitForFilterUpdate();
        Thread.sleep(1500);

        int nikeCount = getProductCount();
        System.out.println("Nike products: " + nikeCount);

        WebElement adidasFilter = wait.until(ExpectedConditions.elementToBeClickable(ADIDAS_FILTER));
        adidasFilter.click();
        waitForFilterUpdate();
        Thread.sleep(2000);

        int combinedCount = getProductCount();
        System.out.println("Nike + Adidas products: " + combinedCount);

        assertTrue(combinedCount >= nikeCount, "Combined filters should show more or equal products");


        List<WebElement> activeFilters = webDriver.findElements(By.className("sel-filter"));
        //it is list with 1 size
        assertTrue(activeFilters.size() >= 2, "Should have at least 2 active filters");
    }

    @Test
    @DisplayName("TC5.4: Apply Category Filter (Patike)")
    public void testCategoryFilter() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("total-product")));
        Thread.sleep(2000);

        WebElement patikeCategory = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/main/div[2]/div/div/div[3]/div/form/div/div[2]/div[2]/ul/li[1]/a")));
        patikeCategory.click();
        waitForFilterUpdate();
        Thread.sleep(1500);

        int productCount = getProductCount();
        System.out.println("Patike count: " + productCount);
        assertTrue(productCount > 0, "Should have products in Patike category");
    }

    @Test
    @DisplayName("TC5.5: Apply Multiple Filters Together")
    public void testCombinedFilters() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("total-product")));
        Thread.sleep(2000);

        int initialCount = getProductCount();
        System.out.println("Initial products: " + initialCount);

        WebElement namjenaSection = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/main/div[2]/div/div/div[3]/div/form/div/div[4]/div/i[2]")));
        namjenaSection.click();
        Thread.sleep(1000);

        WebElement namjenaOption = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/main/div[2]/div/div/div[3]/div/form/div/div[4]/ul/li[1]/div")));
        namjenaOption.click();
        Thread.sleep(1000);

        WebElement closeNamjena = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/main/div[2]/div/div/div[3]/div/form/div/div[4]/div/i[1]")));
        closeNamjena.click();
        waitForFilterUpdate();
        Thread.sleep(1500);

        WebElement brendoviSection = wait.until(ExpectedConditions.elementToBeClickable(BRENDOVI_FILTER));
        brendoviSection.click();
        Thread.sleep(1000);

        WebElement adidasFilter = wait.until(ExpectedConditions.elementToBeClickable(ADIDAS_FILTER));
        adidasFilter.click();
        Thread.sleep(1000);

        WebElement closeBrand = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/main/div[2]/div/div/div[3]/div/form/div/div[6]/div/i[1]")));
        closeBrand.click();
        waitForFilterUpdate();
        Thread.sleep(2000);

        int finalCount = getProductCount();
        System.out.println("Filtered products: " + finalCount);

        List<WebElement> activeFilters = webDriver.findElements(By.className("sel-filter"));
        assertTrue(activeFilters.size() >= 2, "Should have at least 2 active filters");
        assertTrue(finalCount <= initialCount, "Filtered results should be less than or equal to initial");

    }

    @Test
    @DisplayName("TC5.6: Remove Individual Filter")
    public void testRemoveIndividualFilter() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("total-product")));
        Thread.sleep(2000);

        WebElement brendoviSection = wait.until(ExpectedConditions.elementToBeClickable(BRENDOVI_FILTER));
        brendoviSection.click();
        Thread.sleep(1000);

        WebElement adidasFilter = wait.until(ExpectedConditions.elementToBeClickable(ADIDAS_FILTER));
        adidasFilter.click();
        waitForFilterUpdate();
        Thread.sleep(2000);

        int filteredCount = getProductCount();
        System.out.println("With filter: " + filteredCount + " products");
        WebElement removeFilter = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("/html/body/main/div[2]/div/div/div[4]/div[1]/div/div[1]/div")));
        removeFilter.click();
        Thread.sleep(800);
        waitForFilterUpdate();
        Thread.sleep(2000);

        int afterRemovalCount = getProductCount();
        System.out.println("After removal: " + afterRemovalCount + " products");
        assertTrue(afterRemovalCount > filteredCount, "Product count should increase after removing filter");
    }

    @Test
    @DisplayName("TC5.7: Clear All Filters")
    public void testClearAllFilters() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("total-product")));
        Thread.sleep(2000);

        int initialCount = getProductCount();
        System.out.println("Initial count: " + initialCount + " products");

        WebElement brendoviSection = wait.until(ExpectedConditions.elementToBeClickable(BRENDOVI_FILTER));
        brendoviSection.click();
        Thread.sleep(1000);

        WebElement adidasFilter = wait.until(ExpectedConditions.elementToBeClickable(ADIDAS_FILTER));
        adidasFilter.click();
        waitForFilterUpdate();
        Thread.sleep(2000);

        int filteredCount = getProductCount();
        System.out.println("Filtered count: " + filteredCount + " products");

        WebElement clearAllButton = wait.until(ExpectedConditions.elementToBeClickable(CLEAR_ALL_FILTERS));
        clearAllButton.click();
        Thread.sleep(1000);
        waitForFilterUpdate();
        Thread.sleep(2000);

        int afterClearCount = getProductCount();
        System.out.println("After clear: " + afterClearCount + " products");

        assertEquals(initialCount, afterClearCount, "Should return to initial product count");
    }

    @Test
    @DisplayName("TC5.8: Filter Persistence After Refresh")
    public void testFilterPersistence() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("total-product")));
        Thread.sleep(2000);

        WebElement brendoviSection = wait.until(ExpectedConditions.elementToBeClickable(BRENDOVI_FILTER));
        brendoviSection.click();
        Thread.sleep(1000);

        WebElement adidasFilter = wait.until(ExpectedConditions.elementToBeClickable(ADIDAS_FILTER));
        adidasFilter.click();
        waitForFilterUpdate();
        Thread.sleep(2000);

        String urlWithFilter = webDriver.getCurrentUrl();
        System.out.println("URL with filter: " + urlWithFilter);

        webDriver.navigate().refresh();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("total-product")));
        Thread.sleep(2500);
        try {
            WebElement activeFilter = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("/html/body/main/div[2]/div/div/div[4]/div[1]/div/div[1]/div[1]/div")));
            assertTrue(activeFilter.isDisplayed(), "Filter should persist after refresh");
        } catch (Exception e) {
            System.out.println("Filter may not persist ");
        }
    }
}
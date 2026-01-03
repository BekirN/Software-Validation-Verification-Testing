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

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class SearchFunctionality {
    private static WebDriver webDriver;
    private static String baseUrl;

    // Locators - Replace with your manual findings
    private static final By SEARCH_OPEN_ICON = By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[1]/i");
    private static final By SEARCH_INPUT_FIELD = By.id("search-text");
    private static final By PRODUCT_ITEMS = By.className("total-product");
    private static final By NO_RESULTS_MSG = By.className("alert-info");
    private static final By PRODUCT_NAME_LIST = By.xpath("/html/body/main/div[2]/div/div/div[4]/div[2]/div/div[1]/div/div/div[5]/div[5]/a");
    private static final By SEARCH_SUGGESTION_BOX = By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[1]/form/div/div/div/div[1]/div/div/div/div[1]/div/div/div[1]");

    @BeforeEach
    public void setUp() {
        System.setProperty("webdriver.chrome.driver", "C:/Users/user/Desktop/chromedriver-win64/chromedriver.exe");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--force-device-scale-factor=0.8");
        webDriver = new ChromeDriver(options);
        webDriver.manage().window().maximize();
        baseUrl = "https://www.sportvision.me";
    }

    @AfterEach
    public void tearDown() {
        if (webDriver != null) {
            webDriver.quit();
        }
    }

    @Test
    @DisplayName("TC4.1: Search with valid keyword")
    public void testValidSearch() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(1000);
        webDriver.findElement(SEARCH_OPEN_ICON).click();
        Thread.sleep(500);
        webDriver.findElement(SEARCH_INPUT_FIELD).sendKeys("Nike");
        Thread.sleep(200);
        webDriver.findElement(SEARCH_INPUT_FIELD).sendKeys(Keys.ENTER);
        Thread.sleep(2000);

        List<WebElement> results = webDriver.findElements(PRODUCT_ITEMS);
        assertTrue(results.size() > 0, "Should display products for keyword 'Nike'");
    }

    @Test
    @DisplayName("TC4.2: Search with empty field")
    public void testEmptySearch() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(1000);
        webDriver.findElement(SEARCH_OPEN_ICON).click();
        Thread.sleep(500);
        webDriver.findElement(SEARCH_INPUT_FIELD).sendKeys(Keys.ENTER);
        Thread.sleep(1000);

        // Verify we are still on the same page or showing a validation message
        String currentUrl = webDriver.getCurrentUrl();
        assertTrue(currentUrl.equals(baseUrl + "/") || currentUrl.contains("search"), "Empty search should not proceed or should stay on homepage");
    }

    @Test
    @DisplayName("TC4.3: Search with special characters")
    public void testSpecialCharacterSearch() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(1000);
        webDriver.findElement(SEARCH_OPEN_ICON).click();
        Thread.sleep(500);
        webDriver.findElement(SEARCH_INPUT_FIELD).sendKeys("!@#$%^&*");
        Thread.sleep(300);
        webDriver.findElement(SEARCH_INPUT_FIELD).sendKeys(Keys.ENTER);
        Thread.sleep(2000);

        assertTrue(webDriver.findElement(NO_RESULTS_MSG).isDisplayed() ,
                "Should show no results message for special characters");//this is not properly handled
        System.out.println("It does not handle invalid special charaters input instead it returns {'flag':false,'info':'Not allowed char in request'}");
    }

    @Test
    @DisplayName("TC4.4: Verify search results display accuracy")
    public void testSearchRelevancy() throws InterruptedException {
        String keyword = "Adidas";
        webDriver.get(baseUrl);
        Thread.sleep(1000);
        webDriver.findElement(SEARCH_OPEN_ICON).click();
        Thread.sleep(500);
        webDriver.findElement(SEARCH_INPUT_FIELD).sendKeys(keyword);
        webDriver.findElement(SEARCH_INPUT_FIELD).sendKeys(Keys.ENTER);
        Thread.sleep(2000);

        List<WebElement> productNames = webDriver.findElements(PRODUCT_NAME_LIST);
        Thread.sleep(300);
        String firstProductName = productNames.getFirst().getText().toLowerCase();
        Thread.sleep(300);
        assertTrue(firstProductName.contains(keyword.toLowerCase()), "The first product name should contain the keyword 'Adidas'");
    }

    @Test
    @DisplayName("TC4.5: Verify 'no results' message for non-existent items")
    public void testNoResultsMessage() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(1000);
        webDriver.findElement(SEARCH_OPEN_ICON).click();
        Thread.sleep(500);
        webDriver.findElement(SEARCH_INPUT_FIELD).sendKeys("SvemirskiBrod123");
        webDriver.findElement(SEARCH_INPUT_FIELD).sendKeys(Keys.ENTER);
        Thread.sleep(2000);

        String errorText = webDriver.findElement(NO_RESULTS_MSG).getText();
        assertTrue(errorText.toLowerCase().contains("nisu pronađeni") || errorText.toLowerCase().contains("nema rezultata"), "Should see a 'no results' message");
    }

    @Test
    @DisplayName("TC4.6: Verify search suggestions/autocomplete")
    public void testSearchSuggestions() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(1000);
        webDriver.findElement(SEARCH_OPEN_ICON).click();
        Thread.sleep(500);
        webDriver.findElement(SEARCH_INPUT_FIELD).sendKeys("Nik"); // Partial keyword
        Thread.sleep(1500); // Wait for suggestions to load

        WebElement suggestions = webDriver.findElement(SEARCH_SUGGESTION_BOX);
        assertTrue(suggestions.isDisplayed(), "Search suggestions dropdown should appear while typing");
    }
}

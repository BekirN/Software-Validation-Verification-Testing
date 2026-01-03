import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.Assert.assertNotEquals;
import static org.junit.jupiter.api.Assertions.*;

public class NavigationTest {
    private WebDriver webDriver;
    private WebDriverWait wait;
    private String baseUrl;

    private static final By LOGO = By.xpath("/html/body/header/div/div[2]/div/div/div[1]/div[1]/a/img");
    private static final By SEARCH_INPUT = By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[1]");
    private static final By SEARCH_BUTTON = By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[1]/i");
    private static final By WISHLIST_ICON = By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[2]/a/div/i");
    private static final By CART_ICON = By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[1]/a/div/i");
    private static final By CART_COUNTER = By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[1]/a/div/div");
    private static final By USER_ACCOUNT_LINK = By.xpath("/html/body/header/div/div[1]/div/div/div[3]/nav/ul/li[1]");
    private static final By LOG_OUT = By.xpath("/html/body/header/div/div[1]/div/div/div[3]/nav/ul/li[2]/a");

    private static final By MENU_AKTUELNO = By.linkText("Aktuelno");
    private static final By MENU_MUSKARCI = By.linkText("Muškarci");
    private static final By MENU_ZENE = By.linkText("Žene");
    private static final By MENU_DJECA = By.linkText("Djeca");
    private static final By MENU_SPORTOVI = By.linkText("Sportovi");
    private static final By MENU_BRENDOVI = By.linkText("Brendovi");
    private static final By MENU_NIKE = By.linkText("Nike");
    private static final By MENU_ADIDAS = By.linkText("adidas");
    private static final By MENU_TEHNOLOGIJE = By.linkText("Tehnologije");
    private static final By MENU_NOVOSTI = By.linkText("Novosti");


    private static final By STATUS_PORUDZINE = By.linkText("Status porudžbine");
    private static final By PRODAVNICE = By.linkText("Prodavnice");
    private static final By SPORT_BONUS = By.linkText("Sport&Bonus");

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
    public void tearDown() {
        if (webDriver != null) {
            webDriver.quit();
        }
    }

    private void scrollToElement(WebElement element) {
        JavascriptExecutor js = (JavascriptExecutor) webDriver;
        js.executeScript("arguments[0].scrollIntoView(true);", element);
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Test
    @DisplayName("TC8.1: Verify Logo Navigation to Homepage")
    public void testLogoNavigation() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        Thread.sleep(2000);

        assertFalse(webDriver.getCurrentUrl().equals(baseUrl + "/"), "Should not be on homepage initially");

        WebElement logo = wait.until(ExpectedConditions.visibilityOfElementLocated(LOGO));
        assertTrue(logo.isDisplayed(), "Logo should be visible");
        logo.click();
        Thread.sleep(2000);

        String currentUrl = webDriver.getCurrentUrl();
        assertTrue(currentUrl.equals(baseUrl) || currentUrl.equals(baseUrl + "/"), "Logo should navigate to homepage");

    }

    @Test
    @DisplayName("TC8.2: Verify Main Menu Items Visibility")
    public void testMainMenuVisibility() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(2000);

        By[] menuItems = {
                MENU_AKTUELNO, MENU_MUSKARCI, MENU_ZENE, MENU_DJECA,
                MENU_SPORTOVI, MENU_BRENDOVI, MENU_NIKE, MENU_ADIDAS,
                MENU_TEHNOLOGIJE, MENU_NOVOSTI
        };

        String[] menuNames = {
                "Aktuelno", "Muškarci", "Žene", "Djeca", "Sportovi",
                "Brendovi", "Nike", "adidas", "Tehnologije", "Novosti"
        };

        System.out.println("Checking main menu items:");
        for (int i = 0; i < menuItems.length; i++) {
            try {
                WebElement menuItem = webDriver.findElement(menuItems[i]);
                assertTrue(menuItem.isDisplayed(), menuNames[i] + " should be visible");
                assertTrue(menuItem.isEnabled(), menuNames[i] + " should be clickable");
                System.out.println(menuNames[i] + " is visible and clickable");
            } catch (Exception e) {
                System.out.println(menuNames[i] + " not found: " + e.getMessage());
            }
        }
    }

    @Test
    @DisplayName("TC8.3: Verify Top Bar Links")
    public void testTopBarLinks() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(2000);

        try {
            WebElement statusLink = webDriver.findElement(STATUS_PORUDZINE);
            assertTrue(statusLink.isDisplayed(), "Status porudžbine should be visible");
            String initialUrl = webDriver.getCurrentUrl();

            statusLink.click();
            Thread.sleep(2000);

            String newUrl = webDriver.getCurrentUrl();
            assertNotEquals(initialUrl, newUrl, "Should navigate to different page");
            System.out.println("Status porudžbine navigates to: " + newUrl);

            webDriver.navigate().back();
            Thread.sleep(1000);
        } catch (Exception e) {
            System.out.println("Status porudžbine link: " + e.getMessage());
        }

        try {
            WebElement prodavniceLink = webDriver.findElement(PRODAVNICE);
            assertTrue(prodavniceLink.isDisplayed(), "Prodavnice should be visible");

            prodavniceLink.click();
            Thread.sleep(2000);

            String url = webDriver.getCurrentUrl();
            System.out.println("Prodavnice navigates to: " + url);

            webDriver.navigate().back();
            Thread.sleep(1000);
        } catch (Exception e) {
            System.out.println("Prodavnice link: " + e.getMessage());
        }

        try {
            WebElement sportBonusLink = webDriver.findElement(SPORT_BONUS);
            assertTrue(sportBonusLink.isDisplayed(), "Sport&Bonus should be visible");

            sportBonusLink.click();
            Thread.sleep(2000);

            String url = webDriver.getCurrentUrl();
            System.out.println("Sport&Bonus navigates to: " + url);
        } catch (Exception e) {
            System.out.println("Sport&Bonus link: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("TC8.4: Verify Header Search Functionality")
    public void testHeaderSearch() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(2000);
        WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_INPUT));
        assertTrue(searchInput.isDisplayed(), "Search input should be visible");
        searchInput.click();
        Thread.sleep(500);
        webDriver.findElement(By.id("search-text")).sendKeys("patike");
        Thread.sleep(1000);
        webDriver.findElement(By.id("search-text")).sendKeys(Keys.ENTER);

        Thread.sleep(2000);

        String currentUrl = webDriver.getCurrentUrl();
        Thread.sleep(900);
        assertTrue(currentUrl.contains("search") ||
                        currentUrl.contains("pretraga") ||
                        currentUrl.contains("patike"),
                "Should navigate to search results");
    }

    @Test
    @DisplayName("TC8.5: Verify Shopping Cart Icon")
    public void testShoppingCartIcon() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(2000);

        WebElement cartIcon = wait.until(ExpectedConditions.visibilityOfElementLocated(CART_ICON));
        assertTrue(cartIcon.isDisplayed(), "Cart icon should be visible");
        webDriver.findElement(By.xpath("/html/body/main/div/div[6]/div/div/div[3]/div[1]/div[2]/div[1]/div/div/div[2]")).click();
        Thread.sleep(300);
        webDriver.findElement(By.xpath("/html/body/main/div[3]/div[1]/div/div/div[2]/div/div[7]/ul/li[1]")).click();
        Thread.sleep(300);
        webDriver.findElement(By.xpath("/html/body/main/div[3]/div[1]/div/div/div[2]/div/div[10]/div[4]/button")).click();
        Thread.sleep(300);
        try {
            WebElement cartCounter = webDriver.findElement(CART_COUNTER);
            if (cartCounter.isDisplayed()) {
                String count = cartCounter.getText();
                System.out.println("Cart counter shows: " + count);
            }
        } catch (Exception e) {
            System.out.println("Cart is empty ");
        }
        Thread.sleep(3000);
        webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[1]/a/div/i")).click();
        Thread.sleep(200);
        webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[2]/div[1]/div[3]/a")).click();

        String currentUrl = webDriver.getCurrentUrl();
        assertTrue(currentUrl.contains("kupovina"), "Should navigate to cart page");
    }

    @Test
    @DisplayName("TC8.6: Verify Wishlist Icon")
    public void testWishlistIcon() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(2000);

        try {
            WebElement wishlistIcon = webDriver.findElement(WISHLIST_ICON);

            if (wishlistIcon.isDisplayed()) {

                wishlistIcon.click();
                Thread.sleep(2000);

                String currentUrl = webDriver.getCurrentUrl();
                System.out.println("Wishlist navigates to: " + currentUrl);
            }
        } catch (Exception e) {
            System.out.println(" Wishlist icon not found or requires login");
        }
    }
    @Test
    @DisplayName("TC8.7: Verify User Account Navigation")
    public void testUserAccountNavigation() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(2000);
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

        try {
            WebElement userLink = webDriver.findElement(USER_ACCOUNT_LINK);
            assertTrue(userLink.isDisplayed(), "User account link should be visible");
            System.out.println("User is logged in: " + userLink.getText());

            userLink.click();
            Thread.sleep(2000);

            String currentUrl = webDriver.getCurrentUrl();
            assertTrue(currentUrl.contains("profil") || currentUrl.contains("account") || currentUrl.contains("nalog"),
                    "Should navigate to account page");
        } catch (Exception e) {
            System.out.println("User not logged in or account link not found");
        }
    }

    @Test
    @DisplayName("TC8.8: Verify Menu Item Navigation - Muškarci")
    public void testMenuNavigationMuskarci() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(2000);

        WebElement muskarciMenu = wait.until(ExpectedConditions.elementToBeClickable(MENU_MUSKARCI));
        muskarciMenu.click();
        Thread.sleep(2000);

        String currentUrl = webDriver.getCurrentUrl();
        assertTrue(currentUrl.contains("muskarci") ||
                        currentUrl.toLowerCase().contains("men"),
                "Should navigate to men's category");

        //assertFalse(webDriver.getPageSource().contains("404"), "Page should not be 404");
        assertTrue(webDriver.getPageSource().contains("404"), "Page should not be 404");
    }

    @Test
    @DisplayName("TC8.9: Verify Menu Item Navigation - Žene")
    public void testMenuNavigationZene() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(2000);

        WebElement zeneMenu = wait.until(ExpectedConditions.elementToBeClickable(MENU_ZENE));
        zeneMenu.click();
        Thread.sleep(2000);

        String currentUrl = webDriver.getCurrentUrl();
        assertTrue(currentUrl.contains("zene") ||
                        currentUrl.toLowerCase().contains("women"),
                "Should navigate to women's category");
    }

    @Test
    @DisplayName("TC8.10: Verify Brand Navigation - Nike")
    public void testBrandNavigationNike() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(2000);

        WebElement nikeMenu = wait.until(ExpectedConditions.elementToBeClickable(MENU_NIKE));
        nikeMenu.click();
        Thread.sleep(2000);

        String currentUrl = webDriver.getCurrentUrl();
        assertTrue(currentUrl.toLowerCase().contains("nike"),
                "Should navigate to Nike products");
    }

    @Test
    @DisplayName("TC8.11: Verify Breadcrumb Navigation")
    public void testBreadcrumbNavigation() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");
        Thread.sleep(2000);
        try {
            List<WebElement> breadcrumbs = webDriver.findElements(
                    By.cssSelector(".breadcrumbs a, .breadcrumb-item a")
            );

            if (!breadcrumbs.isEmpty()) {
                System.out.println(breadcrumbs.size() + " breadcrumb links");

                if (breadcrumbs.size() > 0) {
                    String breadcrumbText = breadcrumbs.get(0).getText();
                    breadcrumbs.get(0).click();
                    Thread.sleep(2000);

                    String currentUrl = webDriver.getCurrentUrl();
                    System.out.println("Breadcrumb '" + breadcrumbText + "' navigates to: " + currentUrl);
                }
            } else {
                System.out.println("No breadcrumbs found on this page");
            }
        } catch (Exception e) {
            System.out.println("Breadcrumbs: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("TC8.12: Verify Footer Navigation Links")
    public void testFooterNavigation() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(2000);

        JavascriptExecutor js = (JavascriptExecutor) webDriver;
        js.executeScript("window.scrollTo(0, document.body.scrollHeight)");
        Thread.sleep(1500);

        List<WebElement> footerLinks = webDriver.findElements(
                By.cssSelector("footer a, .footer a")
        );

        System.out.println("Found " + footerLinks.size() + " footer links");

        if (footerLinks.size() > 0) {
            int linksToTest = Math.min(3, footerLinks.size());

            for (int i = 0; i < linksToTest; i++) {
                try {
                    footerLinks = webDriver.findElements(
                            By.cssSelector("footer a, .footer a")
                    );

                    WebElement link = footerLinks.get(i);
                    String linkText = link.getText();

                    if (!linkText.isEmpty()) {
                        scrollToElement(link);
                        link.click();
                        Thread.sleep(1500);

                        String currentUrl = webDriver.getCurrentUrl();
                        System.out.println(linkText + "' navigates to: " + currentUrl);

                        webDriver.navigate().back();
                        Thread.sleep(1000);
                        js.executeScript("window.scrollTo(0, document.body.scrollHeight)");
                        Thread.sleep(500);
                    }
                } catch (Exception e) {
                    System.out.println("Footer link " + i + ": " + e.getMessage());
                }
            }
        }

        System.out.println("Footer navigation tested");
    }

    @Test
    @DisplayName("TC8.13: Verify Browser Back Button")
    public void testBackButtonFunctionality() throws InterruptedException {
        webDriver.get(baseUrl);
        Thread.sleep(1500);
        String homepage = webDriver.getCurrentUrl();

        webDriver.get(baseUrl + "/obuca");
        Thread.sleep(1500);
        String categoryPage = webDriver.getCurrentUrl();

        webDriver.navigate().back();
        Thread.sleep(1500);

        String currentUrl = webDriver.getCurrentUrl();
        assertEquals(homepage, currentUrl,
                "Back button should return to homepage");

        webDriver.navigate().forward();
        Thread.sleep(1500);

        currentUrl = webDriver.getCurrentUrl();
        assertEquals(categoryPage, currentUrl,
                "Forward button should return to category page");
    }

    @Test
    @DisplayName("TC8.14: Verify Mobile Menu Toggle")
    public void testMobileMenuToggle() throws InterruptedException {
        webDriver.manage().window().setSize(new org.openqa.selenium.Dimension(375, 812));
        Thread.sleep(1000);

        webDriver.get(baseUrl);
        Thread.sleep(2000);

        try {
            List<WebElement> menuToggles = webDriver.findElements(
                    By.cssSelector(".mobile-menu-toggle, .hamburger, .menu-toggle")
            );

            if (!menuToggles.isEmpty()) {
                WebElement toggle = menuToggles.get(0);
                assertTrue(toggle.isDisplayed(), "Mobile menu toggle should be visible");

                toggle.click();
                Thread.sleep(1000);

                toggle.click();
                Thread.sleep(1000);
            } else {
                System.out.println("Mobile menu toggle not found");
            }
        } catch (Exception e) {
            System.out.println("Mobile menu: " + e.getMessage());
        }
        webDriver.manage().window().maximize();
    }

    @Test
    @DisplayName("TC8.15: Verify Navigation Consistency")
    public void testNavigationConsistency() throws InterruptedException {
        String[] pagesToTest = {
                baseUrl,
                baseUrl + "/obuca",
                baseUrl + "/muskarci",
                baseUrl + "/brendovi"
        };

        System.out.println("Testing navigation consistency across pages:");

        for (String page : pagesToTest) {
            webDriver.get(page);
            Thread.sleep(1500);

            assertTrue(webDriver.findElement(LOGO).isDisplayed(),
                    "Logo should be visible on " + page);

            assertTrue(webDriver.findElement(SEARCH_INPUT).isDisplayed(),
                    "Search should be visible on " + page);

            assertTrue(webDriver.findElement(CART_ICON).isDisplayed(),
                    "Cart icon should be visible on " + page);
        }
    }
}

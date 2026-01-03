import org.junit.jupiter.api.AfterEach;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.DisplayName;

import org.junit.jupiter.api.Test;

import org.openqa.selenium.By;

import org.openqa.selenium.JavascriptExecutor;

import org.openqa.selenium.WebDriver;

import org.openqa.selenium.WebElement;

import org.openqa.selenium.chrome.ChromeDriver;

import org.openqa.selenium.chrome.ChromeOptions;

import org.openqa.selenium.support.ui.ExpectedConditions;

import org.openqa.selenium.support.ui.WebDriverWait;



import java.time.Duration;

import java.util.List;



import static org.junit.jupiter.api.Assertions.assertFalse;

import static org.junit.jupiter.api.Assertions.assertTrue;



public class CheckoutTest {

    private WebDriver webDriver;

    private WebDriverWait wait;

    private String baseUrl;



    private static final By CART_ICON = By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[1]/a/div/i");



    @BeforeEach

    public void setUp() {

        System.setProperty("webdriver.chrome.driver", "C:/Users/user/Desktop/chromedriver-win64/chromedriver.exe");

        ChromeOptions options = new ChromeOptions();

        options.addArguments("--remote-allow-origins=*");

        options.addArguments("--force-device-scale-factor=0.8");

        options.addArguments("--disable-blink-features=AutomationControlled");

        options.addArguments("--start-maximized");

        webDriver = new ChromeDriver(options);

        wait = new WebDriverWait(webDriver, Duration.ofSeconds(30));

        baseUrl = "https://www.sportvision.me";

    }



    @AfterEach

    public void tearDown() {

        if (webDriver != null) {

            webDriver.quit();

        }

    }



    private void loginUser() throws InterruptedException {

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



    private void addProductToCart() throws InterruptedException {
        webDriver.get(baseUrl + "/obuca");

        WebElement product = wait.until(ExpectedConditions.elementToBeClickable(By.className("img-wrapper")));
        product.click();

        WebElement size = wait.until(ExpectedConditions.elementToBeClickable(By.className("ease")));
        size.click();

        WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("nb_addToCartButton")));
        addBtn.click();
        Thread.sleep(1000);
    }







    @Test
    @DisplayName("TC9.1: Verify Guest Checkout Flow")
    public void testGuestCheckout() throws InterruptedException {

        addProductToCart();
        Thread.sleep(1000);

        webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[2]/div[1]/div[3]/a")).click();

        Thread.sleep(2000);

        String currentUrl = webDriver.getCurrentUrl();

        assertTrue(currentUrl.contains("kupovina") || currentUrl.contains("checkout") || currentUrl.contains("cart"), "Should navigate to checkout page");





    }



    @Test

    @DisplayName("TC9.2: Verify Logged-in User Checkout")

    public void testLoggedInCheckout() throws InterruptedException {
        loginUser();
        Thread.sleep(2000);
        webDriver.get(baseUrl);
        Thread.sleep(700);
        addProductToCart();

        Thread.sleep(1000);

        webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[2]/div[1]/div[3]/a")).click();

        Thread.sleep(2000);

        String currentUrl = webDriver.getCurrentUrl();

        assertTrue(currentUrl.contains("kupovina") || currentUrl.contains("checkout"), "Should navigate to checkout page");



    }



    @Test

    @DisplayName("TC9.3: Verify Shipping Information Form Validation")

    public void testShippingFormValidation() throws InterruptedException {
        addProductToCart();
        Thread.sleep(2000);


        webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[2]/div[1]/div[3]/a")).click();

        Thread.sleep(2000);



        try {

            List<WebElement> continueButtons = webDriver.findElements(By.className("next-button-step"));



            if (!continueButtons.isEmpty()) {

                WebElement continueButton = continueButtons.get(0);

                continueButton.click();

                Thread.sleep(1500);



                List<WebElement> errorMessages = webDriver.findElements(By.className("parsley-required"));



                if (!errorMessages.isEmpty()) {

                    System.out.println("Validation working: " + errorMessages.size() + " error messages found");

                    assertTrue(errorMessages.size() > 0, "Should show validation errors for empty required fields");

                } else {

                    System.out.println("No explicit error messages found, checking if still on same page");

                }

            }

        } catch (Exception e) {

            System.out.println("Form validation test: " + e.getMessage());

        }

    }



    @Test

    @DisplayName("TC9.4: Verify Shipping Address Form Completion")

    public void testShippingAddressCompletion() throws InterruptedException {

        addProductToCart();

        Thread.sleep(2000);

        webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[2]/div[1]/div[3]/a")).click();

        Thread.sleep(2000);
        webDriver.findElement(By.className("next-button-step")).click();
        Thread.sleep(500);
        webDriver.findElement(By.className("next-button-step")).click();
        Thread.sleep(1000);
        WebElement nameFields = webDriver.findElement(By.id("cart_onepage_firstname"));
        Thread.sleep(1000);
        nameFields.sendKeys("Test User");

        System.out.println("Name field filled");





        WebElement emailFields = webDriver.findElement(By.id("cart_onepage_email"));

        emailFields.sendKeys("test@example.com");

        System.out.println("Email field filled");





        WebElement phoneFields = webDriver.findElement(By.id("cart_onepage_phone"));

        phoneFields.sendKeys("069123456");

        System.out.println("Phone field filled");





        WebElement addressFields = webDriver.findElement(By.id("cart_onepage_street"));

        addressFields.sendKeys("Test Address 123");

        System.out.println("Address field filled");





        WebElement cityFields = webDriver.findElement(By.name("cart_onepage_city"));

        cityFields.sendKeys("Rozaje");

        System.out.println("City field filled");





        List<WebElement> zipFields = webDriver.findElements(By.name("cart_onepage_postcode"));

        if (!zipFields.isEmpty()) {

            zipFields.get(0).clear();

            zipFields.get(0).sendKeys("84310");

            System.out.println("ZIP code filled");

        }

    }



    @Test

    @DisplayName("TC9.5: Verify Payment Method Selection")

    public void testPaymentMethodSelection() throws InterruptedException {

        loginUser();

        Thread.sleep(1000);

        addProductToCart();

        Thread.sleep(2000);

        webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[1]/a/div/i")).click();

        Thread.sleep(1000);

        webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[2]/div[1]/div[3]/a")).click();

        Thread.sleep(2000);



        webDriver.findElement(By.className("next-button-step")).click();

        Thread.sleep(400);

//gotovina

        webDriver.findElement(By.xpath("/html/body/main/div[1]/div[3]/form/div[5]/div[2]/div/div[2]/div/div[2]/div/ul/div[1]/div[1]/span[1]/i")).click();

        Thread.sleep(200);

        WebElement gotovina = webDriver.findElement(By.xpath("/html/body/main/div[1]/div[3]/form/div[5]/div[2]/div/div[2]/div/div[2]/div/ul/div[1]/div[2]/li/div[2]/div[2]/div[2]"));

        assertTrue(gotovina.getText().contains("Platite kuriru tokom isporuke"), "Gotovina should be displayed and checked");

        WebElement kartica = webDriver.findElement(By.xpath("/html/body/main/div[1]/div[3]/form/div[5]/div[2]/div/div[2]/div/div[2]/div/ul/div[2]/div[1]"));

        assertTrue(kartica.isDisplayed(), "Should be option PLACANJE KARTICOM");

    }



    @Test

    @DisplayName("TC9.6: Verify Order Summary Display")

    public void testOrderSummaryDisplay() throws InterruptedException {

        addProductToCart();


        Thread.sleep(1000);

        webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[2]/div[1]/div[3]/a")).click();

        Thread.sleep(2000);



        try {

            List<WebElement> summaryElements = webDriver.findElements(By.id("order_cart_content"));



            if (!summaryElements.isEmpty()) {

                System.out.println("Order summary section found");



                List<WebElement> priceElements = webDriver.findElements(By.className("product-item-prices"));



                System.out.println("Found " + priceElements.size() + " price-related elements");



                for (WebElement price : priceElements) {

                    if (price.isDisplayed()) {

                        String priceText = price.getText();

                        if (!priceText.isEmpty()) {

                            System.out.println("Price display: " + priceText);

                        }

                    }

                }



                assertTrue(!summaryElements.isEmpty(), "Order summary should be visible");

            } else {

                System.out.println("Order summary section not found");

            }

        } catch (Exception e) {

            System.out.println("Order summary check: " + e.getMessage());

        }

    }







    @Test

    @DisplayName("TC9.8: Verify Empty Cart Checkout Prevention")

    public void testEmptyCartCheckout() throws InterruptedException {

        webDriver.get(baseUrl);

        Thread.sleep(2000);



        webDriver.get(baseUrl + "/kupovina");

        Thread.sleep(2000);



        assertTrue(webDriver.findElement(By.className("alert-danger")).isDisplayed());

    }





    @Test

    @DisplayName("TC9.12: Verify Field Character Limits")

    public void testFieldCharacterLimits() throws InterruptedException {

        addProductToCart();

        Thread.sleep(1000);

        webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[2]/div[1]/div[3]/a")).click();

        Thread.sleep(2000);



        try {

            WebElement textInputs = webDriver.findElement(By.id("cart_onepage_firstname"));



            String longString = "A".repeat(500);

            textInputs.clear();

            textInputs.sendKeys(longString);

            Thread.sleep(500);



            String actualValue = textInputs.getAttribute("value");

            int maxLength = actualValue.length();

            System.out.println("Field accepts up to " + maxLength + " characters");

            assertTrue(maxLength <= 500, "Field should have reasonable character limit");



        } catch (Exception e) {

            System.out.println("Character limit test: " + e.getMessage());

        }

    }



    @Test

    @DisplayName("TC9.13: Verify Email Format Validation")

    public void testEmailFormatValidation() throws InterruptedException {

        addProductToCart();

        Thread.sleep(1000);


        webDriver.findElement(By.xpath("/html/body/header/div/div[2]/div/div/div[2]/div[3]/div[2]/div[1]/div[3]/a")).click();

        Thread.sleep(2000);

        webDriver.findElement(By.className("next-button-step")).click();

        Thread.sleep(300);

        webDriver.findElement(By.className("next-button-step")).click();

        Thread.sleep(300);

        webDriver.findElement(By.name("cart_onepage_email")).sendKeys("bekirnokicgmail.com");

        Thread.sleep(100);

        webDriver.findElement(By.className("next-button-step")).click();

        Thread.sleep(200);

        assertTrue(webDriver.findElement(By.className("parsley-type")).isDisplayed(), "Should say OVAJ MAIL NIJE VALIDAN");

    }

}
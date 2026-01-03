import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoginAuthTest {
    private static WebDriver webDriver;
    private static String baseUrl;
    private static String PASSWORD = "-";

    @BeforeEach
    public void setUp() {
        System.setProperty("webdriver.chrome.driver", "C:/Users/user/Desktop/chromedriver-win64/chromedriver.exe");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        webDriver = new ChromeDriver(options);
        webDriver.manage().window().maximize();
        baseUrl = "https://www.sportvision.me";
    }
    @AfterEach
    public void tearDown(){
        if (webDriver != null) {
            webDriver.quit();
        }
    }

    @Test
    @DisplayName("TC-1.1: Successful Login with Valid Credentials")
    public void testValidLogin()throws InterruptedException{
        webDriver.get(baseUrl + "/prijava");
        Thread.sleep(2000);
        Thread.sleep(700);
        webDriver.findElement(By.id("login_email")).sendKeys("bekirnokic633@gmail.com");
        webDriver.findElement(By.id("login_password")).sendKeys(PASSWORD);
        Thread.sleep(300);
        webDriver.findElement(By.id("login_submit")).click();
        Thread.sleep(800);

        assertTrue(webDriver.findElement(By.className("item-username")).isDisplayed(), "Should see Your name in top right corner");//dont minimize window
    }

    @Test
    @DisplayName("TC-1.2: Invalid Email")
    public void testInvalidEmail()throws InterruptedException{
        webDriver.get(baseUrl + "/prijava");
        Thread.sleep(2000);
        webDriver.findElement(By.id("login_email")).sendKeys("bekirnokic633.com");
        webDriver.findElement(By.id("login_password")).sendKeys(PASSWORD);
        Thread.sleep(300);
        webDriver.findElement(By.id("login_submit")).click();
        assertTrue(webDriver.findElement(By.className("parsley-type")).isDisplayed(), "Should see error message 'Unesite validan email'");
    }
    @Test
    @DisplayName("TC-1.3: Login Failure - Empty Fields")
    public void testEmptyFields()throws InterruptedException{
        webDriver.get(baseUrl + "/prijava");
        Thread.sleep(2000);
        webDriver.findElement(By.id("login_submit")).click();
        assertTrue(webDriver.findElement(By.className("parsley-required")).isDisplayed(), "Should see error message 'Ovo polje je obavezno'");
    }

    @Test
    @DisplayName("TC-1.4: Login Failure - Wrong Password")
    public void testWrongPassword()throws InterruptedException{
        webDriver.get(baseUrl + "/prijava");
        Thread.sleep(2000);
        webDriver.findElement(By.id("login_email")).sendKeys("bekirnokic633@gmail.com");
        webDriver.findElement(By.id("login_password")).sendKeys("bekirnokic2001234");
        Thread.sleep(300);
        webDriver.findElement(By.id("login_submit")).click();
        Thread.sleep(300);
        assertTrue(webDriver.findElement(By.className("alert")).isDisplayed(), "Should see error message 'Pogresan email adresa ili lozinka'");
    }
    @Test
    @DisplayName("TC-1.5: Forgot Password Option")
    public void forgotPassword()throws InterruptedException{
        webDriver.get(baseUrl + "/prijava");
        Thread.sleep(2000);
        assertTrue( webDriver.findElement(By.xpath("/html/body/main/div[2]/div/div[2]/div[1]/div[2]/form/div[4]/div/div/div/a")).isDisplayed(),"Should see 'Zaboravili ste lozinku ?'");
        webDriver.findElement(By.xpath("/html/body/main/div[2]/div/div[2]/div[1]/div[2]/form/div[4]/div/div/div/a")).click();
        Thread.sleep(300);
        assertTrue(webDriver.getCurrentUrl().contains("zaboravljena-lozinka"), "Should be redirected to page to change your password");
    }

}

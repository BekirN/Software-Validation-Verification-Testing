import org.junit.experimental.theories.internal.ParameterizedAssertionError;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class Registration {
    private static WebDriver webDriver;
    private static String baseUrl;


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
    @DisplayName("TC-2.1: Password Strength Requirement")

    public void testPasswordStrength()throws InterruptedException{
        webDriver.get(baseUrl + "/registracija");
        Thread.sleep(1000);
        webDriver.findElement(By.id("reg_page_password")).sendKeys("123");
        Thread.sleep(300);
        webDriver.findElement(By.id("reg_page_password_repeat")).click();
        Thread.sleep(300);
        assertTrue(webDriver.findElement(By.className("parsley-minlength")).isDisplayed(), "Should see message 'Ovo polje sadrzi manje od 6 karaktera'");
    }

    @Test
    @DisplayName("TC-2.2: Email Already Exists Validation")
    public void existingMailTest()throws InterruptedException{
        webDriver.get(baseUrl + "/registracija");
        Thread.sleep(1000);
        webDriver.findElement(By.id("reg_page_email")).sendKeys("bekirnokic633@gmail.com");
        webDriver.findElement(By.id("reg_page_password_repeat")).click();
        Thread.sleep(300);
        assertTrue(webDriver.findElement(By.className("parsley-remote-page-email")).isDisplayed(), "Should display error 'E-mail vec postoji u sistemu! '");
    }
    @Test
    @DisplayName("TC-2.3: Password Mismatch Validation")
    public void mismatchPassword()throws InterruptedException{
        webDriver.get(baseUrl + "/registracija");
        Thread.sleep(1000);
        webDriver.findElement(By.id("reg_page_password")).sendKeys("123123");
        Thread.sleep(300);
        webDriver.findElement(By.id("reg_page_password_repeat")).sendKeys("12341234");
        webDriver.findElement(By.id("reg_page_email")).click();
        Thread.sleep(300);
        assertTrue(webDriver.findElement(By.className("parsley-equalto")).isDisplayed(), "Should see message 'Lozinke se ne poklapaju'");
    }
    @Test
    @DisplayName("TC-2.4: Registration Checkbox Constraint")
    public void testRegistrationRequirements()throws InterruptedException{
        webDriver.get(baseUrl + "/registracija");
        Thread.sleep(1000);
        WebElement regButton = webDriver.findElement(By.xpath("/html/body/main/div[2]/div/div[2]/div[1]/form/div[2]/div/div[13]/div[1]/div"));
        Thread.sleep(300);
        assertTrue(regButton.isEnabled());
        webDriver.findElement(By.className("btn-success")).click();
        Thread.sleep(300);
        assertTrue(webDriver.findElement(By.className("parsley-required")).isDisplayed(), "Should not register without agreement of terms of use");
    }
    @Test
    @DisplayName("TC-2.5: Phone Number Format Validation")
    public void textInsteadOfNumbers()throws InterruptedException{
        webDriver.get(baseUrl + "/registracija");
        Thread.sleep(300);
        webDriver.findElement(By.name("reg_page_phone")).sendKeys("asdasd");
        webDriver.findElement(By.id("reg_page_email")).click();
        Thread.sleep(300);
        assertTrue(webDriver.findElement(By.className("parsley-pattern")).isDisplayed(), "Should show error message 'Ovo polje nije validno '");
    }

}
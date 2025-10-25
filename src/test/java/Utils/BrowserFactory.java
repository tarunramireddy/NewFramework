package Utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import io.github.bonigarcia.wdm.WebDriverManager;
import com.epam.healenium.SelfHealingDriver;

public class BrowserFactory {

    public static WebDriver getDriver(String browser, String headLess) {
        WebDriver delegate = null;

        if (browser.equalsIgnoreCase("chrome")) {
            WebDriverManager.chromedriver().setup();

            if (headLess.equalsIgnoreCase("yes")) {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--headless");
                options.addArguments("--disable-gpu");
                options.addArguments("--no-sandbox");
                delegate = new ChromeDriver(options);
            } else {
                delegate = new ChromeDriver();
            }

        } else if (browser.equalsIgnoreCase("edge")) {
            WebDriverManager.edgedriver().setup();

            if (headLess.equalsIgnoreCase("yes")) {
                EdgeOptions options = new EdgeOptions();
                options.addArguments("--headless");
                options.addArguments("--disable-gpu");
                options.addArguments("--no-sandbox");
                delegate = new EdgeDriver(options);
            } else {
                delegate = new EdgeDriver();
            }

        } else {
            throw new IllegalArgumentException("Invalid Browser: " + browser + ". Supported browsers are: chrome, edge.");
        }

        // Toggle healing via config (src/test/resources/config.properties -> healingEnabled=yes/no)
        Config config = new Config();
        String healingFlag = config.getProperty("healingEnabled");
        boolean healingEnabled = healingFlag != null && healingFlag.equalsIgnoreCase("yes");

        if (healingEnabled) {
            try {
                return SelfHealingDriver.create(delegate);
            } catch (Exception e) {
                System.out.println("HEALENIUM WARNING: Backend not available, falling back to regular WebDriver. Error: " + e.getMessage());
                return delegate;
            }
        } else {
            return delegate;
        }
    }
}
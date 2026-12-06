import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URL;

/**
 * Фабрика WebDriver.
 *
 * <p>Локальный запуск (по умолчанию): драйвер подготавливается WebDriverManager,
 * ручная установка драйверов не требуется.</p>
 *
 * <p>Удалённый запуск на Selenium Grid: задаётся свойство
 * {@code -Dremote.url=http://localhost:4444/wd/hub}.</p>
 *
 * <p>Управляющие свойства:
 * {@code -Dbrowser} — chrome|firefox (регистр не важен);
 * {@code -Dheadless} — true|false (по умолчанию true);
 * {@code -Dbrowser.version} — версия браузера для Grid.</p>
 */
public final class WebDriverFactory {

    private WebDriverFactory() {
    }

    /**
     * Создаёт WebDriver с настройками по умолчанию.
     *
     * @param webDriverName имя браузера, регистронезависимо
     * @return готовый экземпляр WebDriver
     */
    public static WebDriver create(String webDriverName) {
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));

        switch (BrowserType.fromString(webDriverName)) {
            case CHROME: {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--headless=new", "--window-size=1920,1080");
                if (!headless) {
                    options = new ChromeOptions();
                    options.addArguments("--start-maximized");
                }
                applyBrowserVersion(options);
                return startDriver(options);
            }
            case FIREFOX: {
                FirefoxOptions options = new FirefoxOptions();
                options.addArguments("--headless", "--width=1920", "--height=1080");
                if (!headless) {
                    options = new FirefoxOptions();
                    options.addArguments("--start-maximized");
                }
                applyBrowserVersion(options);
                return startDriver(options);
            }
            default:
                throw new IllegalArgumentException("Неизвестный браузер: " + webDriverName);
        }
    }

    /**
     * Создаёт WebDriver с переданными options (обязательный контракт задания).
     *
     * @param webDriverName имя браузера, регистронезависимо
     * @param options       ChromeOptions или FirefoxOptions
     * @return готовый экземпляр WebDriver
     */
    public static WebDriver create(String webDriverName, Object options) {
        switch (BrowserType.fromString(webDriverName)) {
            case CHROME: {
                ChromeOptions chromeOptions = (ChromeOptions) options;
                applyBrowserVersion(chromeOptions);
                return startDriver(chromeOptions);
            }
            case FIREFOX: {
                FirefoxOptions firefoxOptions = (FirefoxOptions) options;
                applyBrowserVersion(firefoxOptions);
                return startDriver(firefoxOptions);
            }
            default:
                throw new IllegalArgumentException("Неизвестный браузер: " + webDriverName);
        }
    }

    private static void applyBrowserVersion(ChromeOptions options) {
        String version = System.getProperty("browser.version", "").trim();
        if (!version.isEmpty()) {
            options.setBrowserVersion(version);
        }
    }

    private static void applyBrowserVersion(FirefoxOptions options) {
        String version = System.getProperty("browser.version", "").trim();
        if (!version.isEmpty()) {
            options.setBrowserVersion(version);
        }
    }

    private static WebDriver startDriver(ChromeOptions options) {
        String remoteUrl = System.getProperty("remote.url", "").trim();
        if (!remoteUrl.isEmpty()) {
            return createRemote(remoteUrl, options);
        }
        WebDriverManager.chromedriver().setup();
        return new ChromeDriver(options);
    }

    private static WebDriver startDriver(FirefoxOptions options) {
        String remoteUrl = System.getProperty("remote.url", "").trim();
        if (!remoteUrl.isEmpty()) {
            return createRemote(remoteUrl, options);
        }
        WebDriverManager.firefoxdriver().setup();
        return new FirefoxDriver(options);
    }

    private static WebDriver createRemote(String remoteUrl, ChromeOptions options) {
        try {
            return new RemoteWebDriver(new URL(remoteUrl), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Некорректный remote.url: " + remoteUrl, e);
        }
    }

    private static WebDriver createRemote(String remoteUrl, FirefoxOptions options) {
        try {
            return new RemoteWebDriver(new URL(remoteUrl), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Некорректный remote.url: " + remoteUrl, e);
        }
    }
}

import io.qameta.allure.Allure;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Базовый класс UI-тестов: подготовка WebDriver и общие настройки.
 * При падении теста в Allure-отчёт автоматически прикладывается скриншот.
 *
 * <p>Управляющие свойства запуска:
 * {@code -Dbase.url} — адрес стенда;
 * {@code -Dlogin} / {@code -Dpassword} — учётные данные тестового пользователя;
 * {@code -Dbrowser} — браузер (регистр не важен);
 * {@code -Dheadless} — headless-режим;
 * {@code -Dremote.url} — запуск на Selenium Grid.</p>
 */
@ExtendWith(BaseTest.ScreenshotOnFailure.class)
public abstract class BaseTest {

    protected static final String BASE_URL = System.getProperty("base.url",
            "https://wishlist.otus.kartushin.su");
    protected static final String LOGIN = System.getProperty("login", "uitest1203");
    protected static final String PASSWORD = System.getProperty("password", "Test1234");

    protected WebDriver driver;

    @BeforeEach
    public void setUp() {
        driver = WebDriverFactory.create(System.getProperty("browser", "chrome"));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Генерирует уникальное имя с заданным префиксом (для изоляции тестовых данных).
     *
     * @param prefix префикс имени
     * @return уникальное имя
     */
    protected static String unique(String prefix) {
        return prefix + System.currentTimeMillis();
    }

    /**
     * Прикладывает скриншот страницы к Allure-отчёту при падении UI-теста.
     */
    static class ScreenshotOnFailure implements TestWatcher {

        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            Object instance = context.getRequiredTestInstance();
            if (instance instanceof BaseTest baseTest && baseTest.driver != null) {
                try {
                    byte[] png = ((TakesScreenshot) baseTest.driver)
                            .getScreenshotAs(OutputType.BYTES);
                    Allure.getLifecycle().addAttachment(
                            "Скриншот в момент падения", "image/png", "png", png);
                } catch (Exception ignored) {
                    // скриншот не критичен: не мешаем основной ошибке теста
                }
            }
        }
    }
}

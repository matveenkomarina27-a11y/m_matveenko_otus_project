import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;

/**
 * Базовый класс тестов: подготовка WebDriver и общие настройки.
 *
 * <p>Управляющие свойства запуска:
 * {@code -Dbase.url} — адрес стенда;
 * {@code -Dlogin} / {@code -Dpassword} — учётные данные тестового пользователя;
 * {@code -Dbrowser} — браузер (регистр не важен);
 * {@code -Dheadless} — headless-режим;
 * {@code -Dremote.url} — запуск на Selenium Grid.</p>
 */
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
}

package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Базовый класс для всех страниц и компонентов приложения WishList.
 * Содержит общие механизмы: ожидания, поиск элементов, выход из учётной записи.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /**
     * Открывает страницу по абсолютному URL.
     *
     * @param url адрес страницы
     */
    public void open(String url) {
        driver.get(url);
    }

    /**
     * Завершает сеанс текущего пользователя.
     * В разметке приложения «Выйти» — это ссылка с role="button",
     * поэтому локатор ищет и ссылки, и кнопки по частичному тексту.
     */
    public void logout() {
        find(By.xpath("//a[contains(.,'Выйти')] | //button[contains(.,'Выйти')]")).click();
    }

    protected WebElement find(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected List<WebElement> findAll(By locator) {
        return driver.findElements(locator);
    }

    protected void waitInvisible(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Локатор кнопки по точному видимому тексту.
     * В SPA-приложении у кнопок нет id, поэтому текст — самый стабильный признак.
     *
     * @param text точный текст кнопки
     * @return локатор кнопки
     */
    protected static By button(String text) {
        return By.xpath("//button[normalize-space()='" + text + "']");
    }
}

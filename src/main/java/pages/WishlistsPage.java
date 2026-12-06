package pages;

import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Страница «Мои списки» (/wishlists): перечень списков желаний пользователя,
 * создание нового списка, переход к просмотру и удаление.
 */
public class WishlistsPage extends BasePage {

    private static final By CREATE_BUTTON = By.xpath(
            "//button[normalize-space()='Создать новый список']");

    public WishlistsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Ожидает загрузки страницы (признак — кнопка создания списка).
     * Также служит проверкой успешной авторизации.
     */
    public void waitLoaded() {
        find(CREATE_BUTTON);
    }

    /**
     * Открывает модальное окно создания списка.
     *
     * @return компонент модального окна
     */
    public CreateWishlistModal openCreateModal() {
        find(CREATE_BUTTON).click();
        return new CreateWishlistModal(driver);
    }

    /**
     * Открывает страницу списка желаний по его названию.
     *
     * @param title название списка
     * @return страница списка
     */
    public WishlistPage openWishlist(String title) {
        find(rowButton(title, "Просмотр")).click();
        return new WishlistPage(driver);
    }

    /**
     * Проверяет, что список с указанным названием отображается в перечне.
     *
     * @param title название списка
     */
    public void assertWishlistPresent(String title) {
        Assertions.assertTrue(find(titleText(title)).isDisplayed(),
                "Список '" + title + "' должен отображаться в перечне");
    }

    /**
     * Проверяет, что список с указанным названием отсутствует в перечне.
     *
     * @param title название списка
     */
    public void assertWishlistAbsent(String title) {
        waitInvisible(titleText(title));
    }

    private static By titleText(String title) {
        return By.xpath("//*[normalize-space(text())='" + title + "']");
    }

    private static By rowButton(String title, String buttonText) {
        return By.xpath("//*[normalize-space(text())='" + title + "']"
                + "/ancestor::*[.//button[normalize-space()='" + buttonText + "']][1]"
                + "//button[normalize-space()='" + buttonText + "']");
    }
}

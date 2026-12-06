package pages;

import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Страница списка желаний (/wishlists/{id}): заголовок, описание,
 * карточки подарков, добавление подарка, резервирование, удаление списка.
 */
public class WishlistPage extends BasePage {

    private static final By ADD_GIFT_BUTTON = By.xpath(
            "//button[normalize-space()='Добавить подарок']");
    private static final By DELETE_LIST_BUTTON = By.xpath(
            "//button[normalize-space()='Удалить список']");

    public WishlistPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Ожидает загрузки страницы списка.
     */
    public void waitLoaded() {
        find(ADD_GIFT_BUTTON);
    }

    /**
     * Открывает модальное окно добавления подарка.
     *
     * @return компонент модального окна
     */
    public AddGiftModal openAddGiftModal() {
        find(ADD_GIFT_BUTTON).click();
        return new AddGiftModal(driver);
    }

    /**
     * Удаляет текущий список желаний (с подтверждением, если оно появится).
     */
    public void deleteWishlist() {
        find(DELETE_LIST_BUTTON).click();
        acceptAlertIfPresent();
    }

    /**
     * Проверяет, что заголовок страницы соответствует ожидаемому.
     *
     * @param title ожидаемое название списка
     */
    public void assertTitle(String title) {
        Assertions.assertTrue(find(By.xpath("//*[normalize-space(text())='" + title + "']")).isDisplayed(),
                "Заголовок страницы должен быть '" + title + "'");
    }

    /**
     * Проверяет, что подарок с указанным названием отображается на странице.
     *
     * @param giftName название подарка
     */
    public void assertGiftPresent(String giftName) {
        Assertions.assertTrue(find(giftCard(giftName)).isDisplayed(),
                "Подарок '" + giftName + "' должен отображаться на странице списка");
    }

    /**
     * Проверяет, что карточка подарка содержит ожидаемую цену.
     *
     * @param giftName название подарка
     * @param price    ожидаемая цена (подстрока)
     */
    public void assertGiftPrice(String giftName, String price) {
        WebElement card = find(giftCard(giftName));
        Assertions.assertTrue(card.getText().contains(price),
                "Карточка подарка '" + giftName + "' должна содержать цену '" + price + "'");
    }

    /**
     * Резервирует подарок (кнопка «Зарезервировать» в карточке).
     *
     * @param giftName название подарка
     */
    public void reserveGift(String giftName) {
        find(By.xpath(cardXpath(giftName) + "//button[contains(.,'Зарезервировать')]")).click();
    }

    /**
     * Проверяет, что подарок зарезервирован
     * (в карточке появляется кнопка «Снять резерв»).
     * Ожидание обязательно: карточка перерисовывается после ответа сервера.
     *
     * @param giftName название подарка
     */
    public void assertGiftReserved(String giftName) {
        WebElement reserveOffButton = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath(cardXpath(giftName) + "//button[contains(.,'Снять резерв')]")));
        Assertions.assertTrue(reserveOffButton.isDisplayed(),
                "У подарка '" + giftName + "' должна появиться кнопка «Снять резерв»");
    }

    private void acceptAlertIfPresent() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.alertIsPresent());
            driver.switchTo().alert().accept();
        } catch (Exception ignored) {
            // подтверждение не появилось — список удалён без диалога
        }
    }

    private static By giftCard(String name) {
        return By.xpath(cardXpath(name));
    }

    private static String cardXpath(String name) {
        return "//div[contains(@class,'card')][.//*[normalize-space(text())='" + name + "']]";
    }
}

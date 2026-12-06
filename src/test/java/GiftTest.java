import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Test;
import pages.LoginPage;
import pages.WishlistPage;
import pages.WishlistsPage;

/**
 * Функциональности 4 и 5: добавление подарка в список и его резервирование.
 * Сохранение подарка и флага резерва проверяется перелогином (round-trip).
 */
public class GiftTest extends BaseTest {

    private static final Logger log = LogManager.getLogger(GiftTest.class);

    @Test
    public void addAndReserveGiftTest() {
        String wishlistTitle = unique("Список для подарков ");
        String giftName = unique("Подарок ");

        log.info("=== Подготовка: вход и создание списка {} ===", wishlistTitle);
        new LoginPage(driver).open(BASE_URL + "/login");
        new LoginPage(driver).login(LOGIN, PASSWORD);
        WishlistsPage wishlistsPage = new WishlistsPage(driver);
        wishlistsPage.waitLoaded();
        wishlistsPage.openCreateModal().create(wishlistTitle, "Список для теста подарков");

        log.info("=== Добавление подарка: {} ===", giftName);
        WishlistPage wishlistPage = wishlistsPage.openWishlist(wishlistTitle);
        wishlistPage.waitLoaded();
        wishlistPage.openAddGiftModal().add(giftName, "Описание подарка",
                "https://example.com/product", "1500", "https://example.com/image.jpg");
        wishlistPage.assertGiftPresent(giftName);
        wishlistPage.assertGiftPrice(giftName, "1500");
        log.info("Подарок отображается в списке с ценой 1500");

        log.info("=== Резервирование подарка ===");
        wishlistPage.reserveGift(giftName);
        wishlistPage.assertGiftReserved(giftName);
        log.info("Подарок зарезервирован — появилась кнопка «Снять резерв»");

        log.info("Проверка сохранения: выход и повторный вход");
        wishlistPage.logout();
        new LoginPage(driver).login(LOGIN, PASSWORD);
        WishlistsPage wishlistsPageAfterRelogin = new WishlistsPage(driver);
        wishlistsPageAfterRelogin.waitLoaded();
        WishlistPage wishlistPageAfterRelogin = wishlistsPageAfterRelogin.openWishlist(wishlistTitle);
        wishlistPageAfterRelogin.assertGiftPresent(giftName);
        wishlistPageAfterRelogin.assertGiftReserved(giftName);
        log.info("Подарок и резерв сохранились после перелогина — данные на сервере");

        log.info("Очистка: удаление списка");
        wishlistPageAfterRelogin.deleteWishlist();
        log.info("Тест завершён");
    }
}

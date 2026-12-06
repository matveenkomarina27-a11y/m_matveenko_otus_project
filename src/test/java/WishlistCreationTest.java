import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Test;
import pages.LoginPage;
import pages.WishlistPage;
import pages.WishlistsPage;

/**
 * Функциональность 3: создание списка желаний.
 * Включает проверку сохранения данных: список должен остаться
 * после выхода и повторного входа (round-trip вместо прямой проверки БД).
 */
public class WishlistCreationTest extends BaseTest {

    private static final Logger log = LogManager.getLogger(WishlistCreationTest.class);

    @Test
    public void createWishlistAndPersistAfterReloginTest() {
        String title = unique("Список ");

        log.info("=== Создание списка желаний: {} ===", title);
        new LoginPage(driver).open(BASE_URL + "/login");
        new LoginPage(driver).login(LOGIN, PASSWORD);

        WishlistsPage wishlistsPage = new WishlistsPage(driver);
        wishlistsPage.waitLoaded();
        wishlistsPage.openCreateModal().create(title, "Создан автотестом");
        wishlistsPage.assertWishlistPresent(title);
        log.info("Список отображается в перечне «Мои списки»");

        log.info("Проверка сохранения: выход и повторный вход");
        wishlistsPage.logout();
        new LoginPage(driver).login(LOGIN, PASSWORD);
        WishlistsPage wishlistsPageAfterRelogin = new WishlistsPage(driver);
        wishlistsPageAfterRelogin.waitLoaded();
        wishlistsPageAfterRelogin.assertWishlistPresent(title);
        log.info("Список сохранился после перелогина — данные на сервере");

        log.info("Открытие страницы списка и удаление (очистка тестовых данных)");
        WishlistPage wishlistPage = wishlistsPageAfterRelogin.openWishlist(title);
        wishlistPage.assertTitle(title);
        wishlistPage.deleteWishlist();
        log.info("Список удалён — тест завершён");
    }
}

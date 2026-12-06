import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Test;
import pages.LoginPage;
import pages.WishlistsPage;

/**
 * Функциональность 2: авторизация (позитивный и негативный сценарии).
 */
public class LoginTest extends BaseTest {

    private static final Logger log = LogManager.getLogger(LoginTest.class);

    @Test
    public void successfulLoginTest() {
        log.info("=== Авторизация с валидными учётными данными: {} ===", LOGIN);
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL + "/login");
        loginPage.login(LOGIN, PASSWORD);

        new WishlistsPage(driver).waitLoaded();
        log.info("Отображается страница «Мои списки» — вход выполнен");
    }

    @Test
    public void loginWithWrongPasswordTest() {
        log.info("=== Авторизация с неверным паролем ===");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL + "/login");
        loginPage.login(LOGIN, "WrongPassword1");

        loginPage.assertLoginFormVisible();
        log.info("Форма входа осталась на экране — доступ не предоставлен, проверка пройдена");
    }
}

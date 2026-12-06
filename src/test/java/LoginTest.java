import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.LoginPage;
import pages.WishlistsPage;

/**
 * Функциональность 2: авторизация (позитивный и негативный сценарии).
 */
@Epic("WishList")
@Feature("UI: регистрация и авторизация")
public class LoginTest extends BaseTest {

    private static final Logger log = LogManager.getLogger(LoginTest.class);

    @Test
    @Story("Авторизация")
    @DisplayName("Вход с валидными учётными данными")
    public void successfulLoginTest() {
        log.info("=== Авторизация с валидными учётными данными: {} ===", LOGIN);
        Allure.step("Вход пользователем " + LOGIN);
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL + "/login");
        loginPage.login(LOGIN, PASSWORD);

        new WishlistsPage(driver).waitLoaded();
        log.info("Отображается страница «Мои списки» — вход выполнен");
    }

    @Test
    @Story("Авторизация")
    @DisplayName("Вход с неверным паролем не выполняется")
    public void loginWithWrongPasswordTest() {
        log.info("=== Авторизация с неверным паролем ===");
        Allure.step("Попытка входа с неверным паролем");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL + "/login");
        loginPage.login(LOGIN, "WrongPassword1");

        loginPage.assertLoginFormVisible();
        log.info("Форма входа осталась на экране — доступ не предоставлен, проверка пройдена");
    }
}

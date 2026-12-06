import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Test;
import pages.LoginPage;
import pages.RegisterPage;
import pages.WishlistsPage;

/**
 * Функциональность 1: регистрация нового пользователя.
 */
public class RegistrationTest extends BaseTest {

    private static final Logger log = LogManager.getLogger(RegistrationTest.class);

    @Test
    public void registrationTest() {
        String username = unique("reguser");
        String password = "Test1234";

        log.info("=== Регистрация нового пользователя: {} ===", username);
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL + "/register");
        registerPage.register(username, username + "@example.com", password);
        registerPage.assertRedirectedToLogin();
        log.info("Регистрация прошла, выполнен переход на форму входа");

        log.info("Вход под только что зарегистрированным пользователем");
        new LoginPage(driver).login(username, password);
        new WishlistsPage(driver).waitLoaded();
        log.info("Вход выполнен, отображается страница «Мои списки» — проверка пройдена");
    }
}

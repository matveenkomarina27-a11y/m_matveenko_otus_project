package pages;

import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Страница входа в систему («Вход в систему»).
 * Форма отображается на главной странице и по адресу /login.
 */
public class LoginPage extends BasePage {

    private static final By USERNAME_INPUT = By.cssSelector("input[type='text']");
    private static final By PASSWORD_INPUT = By.cssSelector("input[type='password']");
    private static final By HEADING = By.xpath("//*[contains(text(),'Вход в систему')]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Выполняет вход с указанными учётными данными.
     *
     * @param username имя пользователя
     * @param password пароль
     */
    public void login(String username, String password) {
        find(USERNAME_INPUT).sendKeys(username);
        find(PASSWORD_INPUT).sendKeys(password);
        find(button("Войти")).click();
    }

    /**
     * Проверяет, что форма входа отображается
     * (используется как признак неуспешной авторизации).
     */
    public void assertLoginFormVisible() {
        Assertions.assertTrue(find(HEADING).isDisplayed(),
                "Форма «Вход в систему» должна отображаться");
    }
}

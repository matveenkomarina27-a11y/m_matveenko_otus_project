package pages;

import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Страница регистрации нового пользователя (/register).
 */
public class RegisterPage extends BasePage {

    private static final By USERNAME_INPUT = By.cssSelector("input[type='text']");
    private static final By EMAIL_INPUT = By.cssSelector("input[type='email']");
    private static final By PASSWORD_INPUT = By.cssSelector("input[type='password']");
    private static final By LOGIN_HEADING = By.xpath("//*[contains(text(),'Вход в систему')]");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Заполняет и отправляет форму регистрации.
     *
     * @param username имя пользователя
     * @param email    адрес электронной почты
     * @param password пароль
     */
    public void register(String username, String email, String password) {
        find(USERNAME_INPUT).sendKeys(username);
        find(EMAIL_INPUT).sendKeys(email);
        find(PASSWORD_INPUT).sendKeys(password);
        find(button("Зарегистрироваться")).click();
    }

    /**
     * Проверяет, что после регистрации пользователь перенаправлен на форму входа.
     */
    public void assertRedirectedToLogin() {
        Assertions.assertTrue(find(LOGIN_HEADING).isDisplayed(),
                "После регистрации должна отображаться форма «Вход в систему»");
    }
}

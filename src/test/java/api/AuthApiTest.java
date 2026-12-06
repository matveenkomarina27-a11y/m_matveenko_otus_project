package api;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.notNullValue;

/**
 * API-тесты: аутентификация (/api/auth/register, /api/auth/login).
 */
@Epic("WishList")
@Feature("API: аутентификация")
public class AuthApiTest extends ApiBaseTest {

    @Test
    @Story("Регистрация")
    @DisplayName("Регистрация нового пользователя")
    @Description("POST /api/auth/register с валидными данными возвращает 200")
    public void registerNewUserTest() {
        String username = "apiuser" + System.currentTimeMillis();
        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("email", username + "@example.com");
        body.put("password", "Test1234");

        given().spec(spec()).body(body)
                .when().post("/api/auth/register")
                .then()
                .statusCode(200)
                .body(containsString("успешно"));
    }

    @Test
    @Story("Логин")
    @DisplayName("Логин возвращает JWT-токен")
    @Description("POST /api/auth/login возвращает 200 и непустой JWT-токен")
    public void loginReturnsTokenTest() {
        String username = "apilogin" + System.currentTimeMillis();
        given().spec(spec())
                .body(Map.of("username", username, "email", username + "@example.com", "password", "Test1234"))
                .when().post("/api/auth/register")
                .then().statusCode(200);

        String token = given().spec(spec())
                .body(Map.of("username", username, "password", "Test1234"))
                .when().post("/api/auth/login")
                .then()
                .statusCode(200)
                .body("token", notNullValue())
                .body("token", not(is("")))
                .extract().jsonPath().getString("token");

        // JWT состоит из трёх частей, разделённых точками
        org.junit.jupiter.api.Assertions.assertEquals(3, token.split("\\.").length,
                "Токен должен быть в формате JWT (header.payload.signature)");
    }

    @Test
    @Story("Логин")
    @DisplayName("Логин с неверным паролем отклоняется")
    @Description("POST /api/auth/login с неверным паролем не возвращает 200. "
            + "По стандарту ожидается 401; стенд исторически отвечал 403 (BUG-02 из ДЗ 8), "
            + "поэтому тест принимает оба кода.")
    public void loginWithWrongPasswordTest() {
        String username = "apiwrong" + System.currentTimeMillis();
        given().spec(spec())
                .body(Map.of("username", username, "email", username + "@example.com", "password", "Test1234"))
                .when().post("/api/auth/register")
                .then().statusCode(200);

        given().spec(spec())
                .body(Map.of("username", username, "password", "WrongPassword1"))
                .when().post("/api/auth/login")
                .then()
                .statusCode(anyOf(is(401), is(403)));
    }
}

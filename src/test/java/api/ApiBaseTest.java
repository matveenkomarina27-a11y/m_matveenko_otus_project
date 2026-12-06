package api;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Базовый класс API-тестов: базовый URI стенда и вспомогательные методы
 * регистрации/аутентификации. WebDriver не создаётся — тесты работают
 * напрямую с REST API.
 *
 * <p>Адрес API задаётся свойством {@code -Dapi.url}.</p>
 */
public abstract class ApiBaseTest {

    protected static final String API_URL = System.getProperty("api.url",
            "https://api.wishlist.otus.kartushin.su");

    /**
     * Базовая спецификация запроса: JSON, логирование при падении проверок.
     *
     * @return RequestSpecification для построения запросов
     */
    protected static RequestSpecification spec() {
        return new RequestSpecBuilder()
                .setBaseUri(API_URL)
                .setContentType(ContentType.JSON)
                .log(LogDetail.ALL)
                .build();
    }

    /**
     * Базовая спецификация с Bearer-авторизацией.
     *
     * @param token JWT-токен
     * @return RequestSpecification с заголовком Authorization
     */
    protected static RequestSpecification authSpec(String token) {
        return new RequestSpecBuilder()
                .addRequestSpecification(spec())
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }

    /**
     * Регистрирует нового пользователя с уникальным именем и возвращает его JWT-токен.
     *
     * @param prefix префикс имени пользователя
     * @return JWT-токен зарегистрированного пользователя
     */
    protected static String registerAndLogin(String prefix) {
        String username = prefix + System.currentTimeMillis();
        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("email", username + "@example.com");
        body.put("password", "Test1234");

        given().spec(spec()).body(body)
                .when().post("/api/auth/register")
                .then().statusCode(200);

        return given().spec(spec())
                .body(Map.of("username", username, "password", "Test1234"))
                .when().post("/api/auth/login")
                .then().statusCode(200)
                .extract().jsonPath().getString("token");
    }
}

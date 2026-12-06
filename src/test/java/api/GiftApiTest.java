package api;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;

/**
 * API-тесты: подарки (/api/gifts).
 */
@Epic("WishList")
@Feature("API: подарки")
public class GiftApiTest extends ApiBaseTest {

    private String token;
    private String wishlistId;

    @BeforeEach
    public void prepareWishlist() {
        token = registerAndLogin("apigift");
        wishlistId = given().spec(authSpec(token))
                .body(Map.of("title", "Список для API-подарков"))
                .when().post("/api/wishlists")
                .then().statusCode(200)
                .extract().jsonPath().getString("id");
    }

    @Test
    @Story("CRUD подарка")
    @DisplayName("Создание подарка и переключение резерва")
    public void createGiftAndToggleReserveTest() {
        Map<String, Object> gift = new HashMap<>();
        gift.put("name", "API подарок");
        gift.put("description", "создан API-тестом");
        gift.put("price", 1500);

        String giftId = given().spec(authSpec(token))
                .body(gift)
                .when().post("/api/gifts/wishlist/" + wishlistId)
                .then()
                .statusCode(200)
                .body("name", equalTo("API подарок"))
                .body("price", equalTo(1500))
                .body("reserved", equalTo(false))
                .extract().jsonPath().getString("id");

        given().spec(authSpec(token))
                .when().get("/api/gifts/" + giftId)
                .then()
                .statusCode(200)
                .body("id", equalTo(giftId));

        given().spec(authSpec(token))
                .when().put("/api/gifts/" + giftId + "/reserve")
                .then()
                .statusCode(200)
                .body("reserved", equalTo(true));

        given().spec(authSpec(token))
                .when().delete("/api/gifts/" + giftId)
                .then().statusCode(200);

        given().spec(authSpec(token))
                .when().delete("/api/wishlists/" + wishlistId)
                .then().statusCode(200);
    }

    @Test
    @Story("Валидация")
    @DisplayName("Подарок с пустым storeUrl отклоняется (причина бага UI F-02)")
    public void createGiftWithEmptyStoreUrlTest() {
        // Именно эта валидация ломает добавление подарка через UI:
        // форма отправляет пустые строки в необязательных полях ссылок (см. README, F-02)
        given().spec(authSpec(token))
                .body(Map.of("name", "gift", "price", 100, "storeUrl", ""))
                .when().post("/api/gifts/wishlist/" + wishlistId)
                .then().statusCode(anyOf(is(400), is(403)));
    }

    @Test
    @Story("Валидация")
    @DisplayName("Подарок без обязательного price отклоняется")
    public void createGiftWithoutPriceTest() {
        given().spec(authSpec(token))
                .body(Map.of("name", "gift без цены"))
                .when().post("/api/gifts/wishlist/" + wishlistId)
                .then().statusCode(anyOf(is(400), is(403)));
    }
}

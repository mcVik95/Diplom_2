package api;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@Feature("Создание заказов")
public class OrderTest {

    private ApiClient apiClient;
    private String accessToken;

    // Действующие хеши ингредиентов тестового стенда
    private final List<String> ingredients = Arrays.asList(
            "691577430cc94f001a65b859",
            "691577430cc94f001a65b85f"
    );

    @Before
    public void setUp() {
        apiClient = new ApiClient();

        String email = "order_" + UUID.randomUUID() + "@example.com";
        User user = new User(email, "TestPassword123", "Order Test");

        Response registrationResponse = apiClient.registerUser(user);

        assertEquals(200, registrationResponse.statusCode());

        UserResponse userResponse =
                apiClient.parseUserResponse(registrationResponse);

        accessToken = userResponse.getAccessToken();
    }

    @Test
    @Story("Заказ авторизованного пользователя")
    @Description("Проверка создания заказа с авторизацией")
    public void createOrder_authorizedUser() {
        Response response = apiClient.createOrder(ingredients, accessToken);

        assertEquals(200, response.statusCode());

        OrderResponse orderResponse = apiClient.parseOrderResponse(response);

        assertTrue(orderResponse.isSuccess());
    }

    @Test
    @Story("Заказ неавторизованного пользователя")
    @Description("Проверка создания заказа без авторизации")
    public void createOrder_unauthorizedUser() {
        Response response = apiClient.createOrder(ingredients, null);

        assertEquals(200, response.statusCode());

        OrderResponse orderResponse = apiClient.parseOrderResponse(response);

        assertTrue(orderResponse.isSuccess());
    }

    @Test
    @Story("Заказ с ингредиентами")
    @Description("Проверка создания заказа с переданными ингредиентами")
    public void createOrder_withIngredients() {
        Response response = apiClient.createOrder(ingredients, accessToken);

        assertEquals(200, response.statusCode());

        OrderResponse orderResponse = apiClient.parseOrderResponse(response);

        assertTrue(orderResponse.isSuccess());
    }

    @Test
    @Story("Заказ без ингредиентов")
    @Description("Проверка создания заказа с пустым списком ингредиентов")
    public void createOrder_withoutIngredients() {
        Response response = apiClient.createOrder(
                Collections.emptyList(), accessToken
        );

        assertEquals(400, response.statusCode());

        OrderResponse orderResponse = apiClient.parseOrderResponse(response);

        assertEquals(
                "Ingredient ids must be provided",
                orderResponse.getMessage()
        );
    }

    @Test
    @Story("Заказ с неверным хешем ингредиента")
    @Description("Проверка создания заказа с несуществующим ингредиентом")
    public void createOrder_invalidIngredientHash() {
        List<String> invalidIngredients =
                Collections.singletonList("invalid_hash_123");

        Response response = apiClient.createOrder(
                invalidIngredients, accessToken
        );

        assertEquals(500, response.statusCode());
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            apiClient.deleteUser(accessToken);
        }
    }
}
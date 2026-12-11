package api.tests;

import api.steps.ApiClient;
import api.model.*;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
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

        assertEquals(HttpStatus.SC_OK, registrationResponse.statusCode());

        UserResponse userResponse =
                apiClient.parseUserResponse(registrationResponse);

        accessToken = userResponse.getAccessToken();
    }

    @Test
    @Story("Заказ авторизованного пользователя")
    @Description("Проверка создания заказа с авторизацией")
    public void createOrderWithAuthorizedUser() {
        Response response = apiClient.createOrder(ingredients, accessToken);

        assertEquals(HttpStatus.SC_OK, response.statusCode());

        OrderResponse orderResponse = apiClient.parseOrderResponse(response);

        assertTrue(orderResponse.isSuccess());
    }

    @Test
    @Story("Заказ неавторизованного пользователя")
    @Description("Проверка создания заказа без авторизации")
    public void createOrderWithUnauthorizedUser() {
        Response response = apiClient.createOrder(ingredients, null);

        assertEquals(HttpStatus.SC_OK, response.statusCode());

        OrderResponse orderResponse = apiClient.parseOrderResponse(response);

        assertTrue(orderResponse.isSuccess());
    }

    @Test
    @Story("Заказ с ингредиентами")
    @Description("Проверка создания заказа с переданными ингредиентами")
    public void createOrderWithIngredients() {
        Response response = apiClient.createOrder(ingredients, accessToken);

        assertEquals(HttpStatus.SC_OK, response.statusCode());

        OrderResponse orderResponse = apiClient.parseOrderResponse(response);

        assertTrue(orderResponse.isSuccess());
    }

    @Test
    @Story("Заказ без ингредиентов")
    @Description("Проверка создания заказа с пустым списком ингредиентов")
    public void createOrderWithoutIngredients() {
        Response response = apiClient.createOrder(
                Collections.emptyList(), accessToken
        );

        assertEquals(HttpStatus.SC_BAD_REQUEST, response.statusCode());

        OrderResponse orderResponse = apiClient.parseOrderResponse(response);

        assertEquals(
                "Ingredient ids must be provided",
                orderResponse.getMessage()
        );
    }

    @Test
    @Story("Заказ с неверным хешем ингредиента")
    @Description("Проверка создания заказа с несуществующим ингредиентом")
    public void createOrderWithInvalidIngredientHash() {
        List<String> invalidIngredients =
                Collections.singletonList("invalid_hash_123");

        Response response = apiClient.createOrder(
                invalidIngredients, accessToken
        );

        assertEquals(
                HttpStatus.SC_INTERNAL_SERVER_ERROR,
                response.statusCode()
        );

        assertTrue(
                response.asString().contains("Internal Server Error")
        );
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            apiClient.deleteUser(accessToken);
        }
    }
}
package api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Collections;
import java.util.List;

import static io.restassured.RestAssured.given;

public class ApiClient {

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Сериализация Java-объекта в JSON
    private String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Ошибка сериализации объекта в JSON", e);
        }
    }

    // Десериализация JSON-ответа в Java-объект
    public UserResponse parseUserResponse(Response response) {
        try {
            return objectMapper.readValue(response.asString(), UserResponse.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Ошибка десериализации JSON в UserResponse", e);
        }
    }

    // Десериализация JSON-ответа заказа
    public OrderResponse parseOrderResponse(Response response) {
        try {
            return objectMapper.readValue(
                    response.asString(),
                    OrderResponse.class
            );
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Ошибка десериализации JSON в OrderResponse", e
            );
        }
    }

    // Регистрация пользователя
    public Response registerUser(User user) {
        return given()
                .baseUri(ApiConfig.BASE_URL)
                .header("Content-Type", "application/json")
                .body(toJson(user))
                .when()
                .post(ApiConfig.REGISTER_ENDPOINT);
    }

    // Авторизация пользователя
    public Response loginUser(UserCredentials credentials) {
        return given()
                .baseUri(ApiConfig.BASE_URL)
                .header("Content-Type", "application/json")
                .body(toJson(credentials))
                .when()
                .post(ApiConfig.LOGIN_ENDPOINT);
    }

    // Удаление пользователя
    public Response deleteUser(String accessToken) {
        return given()
                .baseUri(ApiConfig.BASE_URL)
                .header("Authorization", accessToken)
                .when()
                .delete(ApiConfig.USER_ENDPOINT);
    }

    // Создание заказа
    public Response createOrder(List<String> ingredients, String accessToken) {
        RequestSpecification request = given()
                .baseUri(ApiConfig.BASE_URL)
                .header("Content-Type", "application/json")
                .body(toJson(Collections.singletonMap("ingredients", ingredients)));

        if (accessToken != null) {
            request.header("Authorization", accessToken);
        }

        return request
                .when()
                .post(ApiConfig.ORDERS_ENDPOINT);
    }
}
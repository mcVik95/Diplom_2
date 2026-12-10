package api.steps;

import api.model.OrderResponse;
import api.model.User;
import api.model.UserCredentials;
import api.model.UserResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Collections;
import java.util.List;

import static io.restassured.RestAssured.given;

public class ApiClient {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Gson gson = new Gson();

    private String toJson(Object object) {
        return gson.toJson(object);
    }

    // Десериализация JSON-ответа в Java-объект
    @Step("Разобрать ответ регистрации пользователя")
    public UserResponse parseUserResponse(Response response) {
        try {
            return objectMapper.readValue(response.asString(), UserResponse.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Ошибка десериализации JSON в UserResponse", e);
        }
    }

    // Десериализация JSON-ответа заказа
    @Step("Разобрать ответ создания заказа")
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
    @Step("Зарегистрировать пользователя")
    public Response registerUser(User user) {
        return given()
                .baseUri(ApiConfig.BASE_URL)
                .header("Content-Type", "application/json")
                .body(toJson(user))
                .when()
                .post(ApiConfig.REGISTER_ENDPOINT);
    }

    // Авторизация пользователя
    @Step("Авторизовать пользователя")
    public Response loginUser(UserCredentials credentials) {
        return given()
                .baseUri(ApiConfig.BASE_URL)
                .header("Content-Type", "application/json")
                .body(toJson(credentials))
                .when()
                .post(ApiConfig.LOGIN_ENDPOINT);
    }

    // Удаление пользователя
    @Step("Удалить пользователя")
    public Response deleteUser(String accessToken) {
        return given()
                .baseUri(ApiConfig.BASE_URL)
                .header("Authorization", accessToken)
                .when()
                .delete(ApiConfig.USER_ENDPOINT);
    }

    // Создание заказа
    @Step("Создать заказ")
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
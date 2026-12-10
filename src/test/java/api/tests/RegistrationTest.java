package api.tests;

import api.steps.ApiClient;
import api.model.*;
import io.restassured.response.Response;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@Feature("Регистрация пользователя")
public class RegistrationTest {

    private ApiClient apiClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        apiClient = new ApiClient();

        String email = "test_" + UUID.randomUUID() + "@yandex.ru";
        user = new User(email, "TestPassword123", "Test User");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            apiClient.deleteUser(accessToken);
        }
    }

    @Test
    @Story("Успешная регистрация")
    @Description("Проверка регистрации нового пользователя с заполненными обязательными полями")
    public void registerUserSuccessfully() {
        Response response = apiClient.registerUser(user);

        assertEquals(200, response.statusCode());

        UserResponse userResponse = apiClient.parseUserResponse(response);

        assertTrue(userResponse.isSuccess());
        assertNotNull(userResponse.getAccessToken());

        accessToken = userResponse.getAccessToken();
    }

    @Test
    @Story("Регистрация уже существующего пользователя")
    @Description("Проверка невозможности повторной регистрации с тем же email")
    public void registerUserAlreadyExists() {
        Response firstResponse = apiClient.registerUser(user);

        assertEquals(200, firstResponse.statusCode());

        UserResponse firstUserResponse =
                apiClient.parseUserResponse(firstResponse);

        assertTrue(firstUserResponse.isSuccess());
        accessToken = firstUserResponse.getAccessToken();

        Response secondResponse = apiClient.registerUser(user);

        assertEquals(403, secondResponse.statusCode());

        UserResponse secondUserResponse =
                apiClient.parseUserResponse(secondResponse);

        assertEquals("User already exists", secondUserResponse.getMessage());
    }

    @Test
    @Story("Регистрация без email")
    @Description("Проверка невозможности регистрации без email")
    public void registerUserWithoutEmail() {
        User userWithoutEmail =
                new User(null, "TestPassword123", "Test User");

        Response response = apiClient.registerUser(userWithoutEmail);

        assertEquals(403, response.statusCode());

        UserResponse userResponse = apiClient.parseUserResponse(response);

        assertEquals(
                "Email, password and name are required fields",
                userResponse.getMessage()
        );
    }

    @Test
    @Story("Регистрация без password")
    @Description("Проверка невозможности регистрации без password")
    public void registerUserWithoutPassword() {
        User userWithoutPassword =
                new User(user.getEmail(), null, "Test User");

        Response response = apiClient.registerUser(userWithoutPassword);

        assertEquals(403, response.statusCode());

        UserResponse userResponse = apiClient.parseUserResponse(response);

        assertEquals(
                "Email, password and name are required fields",
                userResponse.getMessage()
        );
    }

    @Test
    @Story("Регистрация без name")
    @Description("Проверка невозможности регистрации без name")
    public void registerUserWithoutName() {
        User userWithoutName =
                new User(user.getEmail(), "TestPassword123", null);

        Response response = apiClient.registerUser(userWithoutName);

        assertEquals(403, response.statusCode());

        UserResponse userResponse = apiClient.parseUserResponse(response);

        assertEquals(
                "Email, password and name are required fields",
                userResponse.getMessage()
        );
    }
}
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@Feature("Авторизация пользователя")
public class LoginTest {

    private ApiClient apiClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        apiClient = new ApiClient();

        user = new User(
                "login_" + System.currentTimeMillis() + "@yandex.ru",
                "TestPassword123",
                "Test User"
        );

        Response response = apiClient.registerUser(user);

        assertEquals("Пользователь должен успешно зарегистрироваться",
                200, response.statusCode());

        UserResponse userResponse = apiClient.parseUserResponse(response);

        assertTrue("Регистрация должна быть успешной", userResponse.isSuccess());

        accessToken = userResponse.getAccessToken();

        assertNotNull("Токен авторизации не должен быть null", accessToken);
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            apiClient.deleteUser(accessToken);
        }
    }

    @Test
    @Story("Успешная авторизация")
    @Description("Проверка входа пользователя с корректными учетными данными")
    public void loginWithCorrectCredentials() {
        UserCredentials credentials =
                new UserCredentials(user.getEmail(), user.getPassword());

        Response response = apiClient.loginUser(credentials);

        assertEquals(200, response.statusCode());

        UserResponse userResponse = apiClient.parseUserResponse(response);

        assertTrue(userResponse.isSuccess());
        assertEquals(user.getEmail(), userResponse.getUser().getEmail());
    }

    @Test
    @Story("Авторизация с неверным паролем")
    @Description("Проверка невозможности входа с неправильным паролем")
    public void loginWithIncorrectPassword() {
        UserCredentials credentials =
                new UserCredentials(user.getEmail(), "WrongPassword123");

        Response response = apiClient.loginUser(credentials);

        assertEquals(401, response.statusCode());

        UserResponse userResponse = apiClient.parseUserResponse(response);

        assertEquals(
                "email or password are incorrect",
                userResponse.getMessage()
        );
    }

    @Test
    @Story("Авторизация с неверным email")
    @Description("Проверка невозможности входа с незарегистрированным email")
    public void loginWithIncorrectEmail() {
        UserCredentials credentials =
                new UserCredentials(
                        "unknown_" + System.currentTimeMillis() + "@yandex.ru",
                        user.getPassword()
                );

        Response response = apiClient.loginUser(credentials);

        assertEquals(401, response.statusCode());

        UserResponse userResponse = apiClient.parseUserResponse(response);

        assertEquals(
                "email or password are incorrect",
                userResponse.getMessage()
        );
    }
}
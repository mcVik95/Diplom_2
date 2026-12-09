package api;

import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;

import static org.junit.Assert.assertEquals;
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

        UserResponse userResponse = apiClient.parseUserResponse(response);

        accessToken = userResponse.getAccessToken();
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
    public void loginUser_success() {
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
    public void loginUser_wrongPassword() {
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
}
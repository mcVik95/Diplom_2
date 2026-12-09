package api;

import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;

import java.util.UUID;

import static org.junit.Assert.assertEquals;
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
    public void registerUser_success() {
        Response response = apiClient.registerUser(user);

        assertEquals(200, response.statusCode());

        UserResponse userResponse = apiClient.parseUserResponse(response);

        assertTrue(userResponse.isSuccess());
        assertTrue(userResponse.getAccessToken() != null);

        accessToken = userResponse.getAccessToken();
    }

    @Test
    @Story("Регистрация уже существующего пользователя")
    @Description("Проверка невозможности повторной регистрации с тем же email")
    public void registerUser_alreadyExists() {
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
    @Story("Регистрация без обязательного поля")
    @Description("Проверка регистрации без email")
    public void registerUser_withoutEmail() {
        User userWithoutEmail = new User(null, "TestPassword123", "Test User");

        Response response = apiClient.registerUser(userWithoutEmail);

        assertEquals(403, response.statusCode());

        UserResponse userResponse = apiClient.parseUserResponse(response);

        assertEquals(
                "Email, password and name are required fields",
                userResponse.getMessage()
        );
    }
}
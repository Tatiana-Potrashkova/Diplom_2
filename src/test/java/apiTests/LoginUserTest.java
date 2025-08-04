package apiTests;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import service.Credentials;
import service.User;
import service.UserForBurgerService;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@DisplayName("Тесты на логин пользователя")
public class LoginUserTest {

    private static final String INVALID_CREDENTIALS_MESSAGE = "email or password are incorrect";

    private static final String TEST_NAME = "test_username";
    private static final String TEST_EMAIL = "test_email@email.ru";
    private static final String TEST_PASSWORD = "password";

    private static final String INVALID_LOGIN = "invalid@email.com";
    private static final String INVALID_PASSWORD = "invalid_password";

    private UserForBurgerService userForBurgerService;
    private User user;
    private String authToken;

    @BeforeEach
    @DisplayName("Подготовка тестовых данных")
    @Step("Создать тестового пользователя")
    public void before() {
        userForBurgerService = new UserForBurgerService();
        user = new User(TEST_NAME, TEST_EMAIL, TEST_PASSWORD);
        authToken = userForBurgerService.createUser(user).extract().jsonPath().getString("accessToken");
    }

    @AfterEach
    @DisplayName("Очистка тестовых данных")
    @Step("Удалить тестового пользователя")
    public void after() {
        if (authToken != null) {
            userForBurgerService.deleteUser(authToken);
        }
    }

    @Test
    @DisplayName("Успешный логин пользователя")
    public void loginUserSuccess() {
        ValidatableResponse response = userForBurgerService
                .loginUser(Credentials.fromUser(user));

        response.assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.name", equalTo(TEST_NAME))
                .body("user.email", equalTo(TEST_EMAIL))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Test
    @DisplayName("Логин пользователя с неверным логином - ошибка 401")
    public void loginUserInvalidLoginError() {
        ValidatableResponse response = userForBurgerService
                .loginUser(new Credentials(INVALID_LOGIN, user.getPassword()));

        response.assertThat()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo(INVALID_CREDENTIALS_MESSAGE));
    }

    @Test
    @DisplayName("Логин пользователя с неверным паролем - ошибка 401")
    public void loginUserInvalidPasswordError() {
        ValidatableResponse response = userForBurgerService
                .loginUser(new Credentials(user.getEmail(), INVALID_PASSWORD));

        response.assertThat()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo(INVALID_CREDENTIALS_MESSAGE));
    }
}

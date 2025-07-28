import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import service.Credentials;
import service.User;
import service.UserForBurgerService;

import java.util.stream.Stream;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@DisplayName("Тесты на создание пользователя")
public class CreateUserTest {
    private static final String USER_EXIST_MESSAGE = "User already exists";
    private static final String MISSING_DATA_CREATE_MESSAGE = "Email, password and name are required fields";
    private static final String TEST_NAME = "test_username";
    private static final String TEST_EMAIL = "test_email@email.ru";
    private static final String TEST_PASSWORD = "password";

    private UserForBurgerService userForBurgerService;
    private User user;

    @BeforeEach
    public void before() {
        userForBurgerService = new UserForBurgerService();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void after() {
        if (user != null) {
            String authToken = userForBurgerService
                    .loginUser(Credentials.fromUser(user))
                    .extract()
                    .jsonPath()
                    .getString("accessToken");
            userForBurgerService.deleteUser(authToken);
        }
    }

    @Test
    @DisplayName("Успешное создание пользователя - все поля заполнены")
    public void createUserSuccess() {
        user = new User(TEST_NAME, TEST_EMAIL, TEST_PASSWORD);
        ValidatableResponse response = userForBurgerService.createUser(user);
        response.assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.name", equalTo(TEST_NAME))
                .body("user.email", equalTo(TEST_EMAIL))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован - ошибка 403")
    public void createUserAlreadyExistError() {
        user = new User(TEST_NAME, TEST_EMAIL, TEST_PASSWORD);
        userForBurgerService.createUser(user);
        ValidatableResponse response = userForBurgerService.createUser(user);
        response.assertThat()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo(USER_EXIST_MESSAGE));
    }

    @ParameterizedTest
    @DisplayName("Создание пользователя без обязательных полей - ошибка 403")
    @MethodSource("userDataProvider")
    public void createUserWithoutRequiredFieldsError(String testCaseName, User invalidUser) {
        ValidatableResponse response = userForBurgerService.createUser(invalidUser);
        response.assertThat()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo(MISSING_DATA_CREATE_MESSAGE));
    }

    static Stream<Arguments> userDataProvider() {
        return Stream.of(
                Arguments.of("Пользователь без имени",
                        new User("", TEST_EMAIL, TEST_PASSWORD)),
                Arguments.of("Пользователь без email",
                        new User(TEST_NAME, "", TEST_PASSWORD)),
                Arguments.of("Пользователь без пароля",
                        new User(TEST_NAME, TEST_EMAIL, ""))
        );
    }
}

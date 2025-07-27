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

@DisplayName("Тесты на создание пользователя")
public class CreateUserTest {

    private static final String USER_EXIST_MESSAGE = "User already exists";
    private static final String MISSING_DATA_CREATE_MESSAGE = "Email, password and name are required fields";

    private UserForBurgerService userForBurgerService;
    private User user;
    private String authToken;

    @BeforeEach
    public void before() {
        userForBurgerService = new UserForBurgerService();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void after() {
        if (user!=null) {
            authToken = userForBurgerService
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
        user = new User("test_username", "test_email@email.ru", "password");
        ValidatableResponse response = userForBurgerService.createUser(user);
        response.assertThat()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован - ошибка")
    public void createUserAlreadyExistError() {
        user = new User("test_username", "test_email@email.ru", "password");
        userForBurgerService.createUser(user);
        ValidatableResponse response = userForBurgerService.createUser(user);
        response.assertThat()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo(USER_EXIST_MESSAGE));
    }

    @ParameterizedTest
    @DisplayName("Создание пользователя без обязательных полей - ошибка")
    @MethodSource("userDataProvider")
    public void createUserWithoutRequiredFields(String testCaseName, User invalidUser) {
        ValidatableResponse response = userForBurgerService.createUser(invalidUser);
        response.assertThat()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo(MISSING_DATA_CREATE_MESSAGE));
    }

    static Stream<Arguments> userDataProvider() {
        return Stream.of(
                Arguments.of("Пользователь без имени",
                        new User("", "test_email@email.ru", "password")),
                Arguments.of("Пользователь без email",
                        new User("test_username", "", "password")),
                Arguments.of("Пользователь без пароля",
                        new User("test_username", "test_email@email.ru", ""))
        );
    }
}

package apiTests;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import service.User;
import service.UserForBurgerService;

import static org.hamcrest.Matchers.equalTo;

@DisplayName("Тесты на обновление информации о пользователе")
public class UpdateUserTest {

    private static final String UNAUTHORIZED_USER_MESSAGE = "You should be authorised";
    private static final String EXISTING_EMAIL_MESSAGE = "User with such email already exists";

    private static final String TEST_NAME = "test_username";
    private static final String TEST_EMAIL = "test_email@email.ru";
    private static final String TEST_PASSWORD = "password";

    private static final String UPDATED_TEST_NAME = "new_test_username";
    private static final String UPDATED_TEST_EMAIL = "new_test_email@email.ru";
    private static final String UPDATED_TEST_PASSWORD = "new_password";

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
    @DisplayName("Успешное обновление имени авторизованного пользователя")
    public void updateNameAuthorizedUserSuccess() {
        user.setName(UPDATED_TEST_NAME);
        ValidatableResponse response = userForBurgerService
                .updateAuthorizedUser(authToken, user);

        response.assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.name", equalTo(UPDATED_TEST_NAME))
                .body("user.email", equalTo(TEST_EMAIL));

    }

    @Test
    @DisplayName("Успешное обновление email авторизованного пользователя")
    public void updateEmailAuthorizedUserSuccess() {
        user.setEmail(UPDATED_TEST_EMAIL);
        ValidatableResponse response = userForBurgerService
                .updateAuthorizedUser(authToken, user);

        response.assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.name", equalTo(TEST_NAME))
                .body("user.email", equalTo(UPDATED_TEST_EMAIL));

    }

    @Test
    @DisplayName("Успешное обновление пароля авторизованного пользователя")
    public void updatePasswordAuthorizedUserSuccess() {
        user.setPassword(UPDATED_TEST_PASSWORD);
        ValidatableResponse response = userForBurgerService
                .updateAuthorizedUser(authToken, user);

        response.assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.name", equalTo(TEST_NAME))
                .body("user.email", equalTo(TEST_EMAIL));

    }

    @Test
    @DisplayName("Обновление имени пользователя без авторизации - ошибка 401")
    public void updateNameUnauthorizedUserError() {
        user.setName(UPDATED_TEST_NAME);
        ValidatableResponse response = userForBurgerService
                .updateUnauthorizedUser(user);

        response.assertThat()
                .statusCode(401)
                .body("message", equalTo(UNAUTHORIZED_USER_MESSAGE));

        userForBurgerService.getInfoUser(authToken).assertThat()
                .body("user.name", equalTo(TEST_NAME))
                .body("user.email", equalTo(TEST_EMAIL));
    }

    @Test
    @DisplayName("Обновление email пользователя без авторизации - ошибка 401")
    public void updateEmailUnauthorizedUserError() {
        user.setEmail(UPDATED_TEST_EMAIL);
        ValidatableResponse response = userForBurgerService
                .updateUnauthorizedUser(user);

        response.assertThat()
                .statusCode(401)
                .body("message", equalTo(UNAUTHORIZED_USER_MESSAGE));

        userForBurgerService.getInfoUser(authToken).assertThat()
                .body("user.name", equalTo(TEST_NAME))
                .body("user.email", equalTo(TEST_EMAIL));
    }

    @Test
    @DisplayName("Обновление пароля пользователя без авторизации - ошибка 401")
    public void updatePasswordUnauthorizedUserSuccess() {
        user.setPassword(UPDATED_TEST_PASSWORD);
        ValidatableResponse response = userForBurgerService
                .updateUnauthorizedUser(user);

        response.assertThat()
                .statusCode(401)
                .body("message", equalTo(UNAUTHORIZED_USER_MESSAGE));

        userForBurgerService.getInfoUser(authToken).assertThat()
                .body("user.name", equalTo(TEST_NAME))
                .body("user.email", equalTo(TEST_EMAIL));
    }

    @Test
    @DisplayName("Обновление на существующий email - ошибка 403")
    public void updateEmailToExistingEmail() {
        User secondUser = new User("second_user", UPDATED_TEST_EMAIL, "password_second");
        String secondUserAuthToken = userForBurgerService.createUser(secondUser).extract().jsonPath().getString("accessToken");

        user.setEmail(UPDATED_TEST_EMAIL);
        ValidatableResponse response = userForBurgerService
                .updateAuthorizedUser(authToken, user);

        response.assertThat()
                .statusCode(403)
                .body("message", equalTo(EXISTING_EMAIL_MESSAGE));

        userForBurgerService.getInfoUser(authToken).assertThat()
                .body("user.name", equalTo(TEST_NAME))
                .body("user.email", equalTo(TEST_EMAIL));

        userForBurgerService.deleteUser(secondUserAuthToken);
    }
}

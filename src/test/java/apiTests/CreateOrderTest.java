package apiTests;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import service.*;

import static org.hamcrest.Matchers.*;

@DisplayName("Тесты на создание заказа")
public class CreateOrderTest {

    private static final String TEST_USER_NAME = "test_username";
    private static final String TEST_USER_EMAIL = "test_email@email.ru";
    private static final String TEST_USER_PASSWORD = "password";

    private static final String[] VALID_BURGER_INGREDIENTS = {"61c0c5a71d1f82001bdaaa6d", "61c0c5a71d1f82001bdaaa6f", "61c0c5a71d1f82001bdaaa72"};
    private static final String[] INVALID_BURGER_INGREDIENTS = {"invalidIngredient1", "61c0c5a71d1f82001bdaaa6f", "61c0c5a71d1f82001bdaaa72"};

    private static final String TEST_BURGER_NAME = "Spicy бессмертный флюоресцентный бургер";

    private static final String NO_INGREDIENTS_MESSAGE = "Ingredient ids must be provided";

    private UserForBurgerService userForBurgerService;
    private User user;
    private String authToken;
    private OrderForBurgerService orderForBurgerService;
    private Order order;

    @BeforeEach
    @DisplayName("Подготовка тестовых данных")
    @Step("Создать тестового пользователя")
    public void before() {
        userForBurgerService = new UserForBurgerService();
        user = new User(TEST_USER_NAME, TEST_USER_EMAIL, TEST_USER_PASSWORD);
        authToken = userForBurgerService.createUser(user).extract().jsonPath().getString("accessToken");

        orderForBurgerService = new OrderForBurgerService();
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
    @DisplayName("Успешное создание заказа с ингредиентами авторизованным пользователем")
    public void createOrderAuthorizedUserSuccess() {
        order = new Order(VALID_BURGER_INGREDIENTS);
        ValidatableResponse response = orderForBurgerService
                .createOrderAuthorizedUser(authToken, order);

        response.assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", equalTo(TEST_BURGER_NAME))
                .body("order.number", notNullValue())
                .body("order.ingredients", hasSize(3));
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов авторизованным пользователем - ошибка 401")
    public void createOrderAuthorizedUserWithoutIngredientsError() {
        order = new Order(new String[] {});
        ValidatableResponse response = orderForBurgerService
                .createOrderAuthorizedUser(authToken, order);

        response.assertThat()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo(NO_INGREDIENTS_MESSAGE));
    }

    @Test
    @DisplayName("Создание заказа с невалидными ингредиентами авторизованным пользователем - ошибка 500")
    public void createOrderAuthorizedUserWithInvalidIngredientsError() {
        order = new Order(INVALID_BURGER_INGREDIENTS);
        ValidatableResponse response = orderForBurgerService
                .createOrderAuthorizedUser(authToken, order);

        response.assertThat()
                .statusCode(500);
    }

    @Test
    @DisplayName("Создание заказа с ингредиентами неавторизованным пользователем")
    public void createOrderUnauthorizedUser() {
        order = new Order(VALID_BURGER_INGREDIENTS);
        ValidatableResponse response = orderForBurgerService
                .createOrderUnauthorizedUser(order);

        response.assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", equalTo(TEST_BURGER_NAME))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов неавторизованным пользователем - ошибка 401")
    public void createOrderUnauthorizedUserWithoutIngredientsError() {
        order = new Order(new String[] {});
        ValidatableResponse response = orderForBurgerService
                .createOrderUnauthorizedUser(order);

        response.assertThat()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo(NO_INGREDIENTS_MESSAGE));
    }

    @Test
    @DisplayName("Создание заказа с невалидными ингредиентами неавторизованным пользователем - ошибка 500")
    public void createOrderUnauthorizedUserWithInvalidIngredientsError() {
        order = new Order(INVALID_BURGER_INGREDIENTS);
        ValidatableResponse response = orderForBurgerService
                .createOrderUnauthorizedUser(order);

        response.assertThat()
                .statusCode(500);
    }
}

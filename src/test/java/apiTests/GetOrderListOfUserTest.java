package apiTests;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import service.Order;
import service.OrderForBurgerService;
import service.User;
import service.UserForBurgerService;

import static org.hamcrest.Matchers.*;

@DisplayName("Тесты на получение списка заказов пользователя")
public class GetOrderListOfUserTest {

    private static final String TEST_USER_NAME = "test_username";
    private static final String TEST_USER_EMAIL = "test_email@email.ru";
    private static final String TEST_USER_PASSWORD = "password";

    private static final String[] VALID_BURGER_INGREDIENTS = {"61c0c5a71d1f82001bdaaa6d", "61c0c5a71d1f82001bdaaa6f", "61c0c5a71d1f82001bdaaa72"};

    private static final String UNAUTHORIZED_USER_MESSAGE = "You should be authorised";

    private UserForBurgerService userForBurgerService;
    private User user;
    private String authToken;
    private OrderForBurgerService orderForBurgerService;
    private Order order;

    @BeforeEach
    @DisplayName("Подготовка тестовых данных")
    @Step("Создать тестового пользователя и его заказ")
    public void before() {
        userForBurgerService = new UserForBurgerService();
        user = new User(TEST_USER_NAME, TEST_USER_EMAIL, TEST_USER_PASSWORD);
        authToken = userForBurgerService.createUser(user).extract().jsonPath().getString("accessToken");

        orderForBurgerService = new OrderForBurgerService();
        order = new Order(VALID_BURGER_INGREDIENTS);
        orderForBurgerService.createOrderAuthorizedUser(authToken, order);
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
    @DisplayName("Успешное получение списка заказов авторизованного пользователя")
    public void getOrderListOfAuthorizedUserSuccess() {
        ValidatableResponse response = orderForBurgerService
                .getOrderListOfAuthorizedUser(authToken);

        response.assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", hasSize(1))
                .body("total", equalTo(1))
                .body("totalToday", equalTo(1));
    }

    @Test
    @DisplayName("Получение списка заказов неавторизованным пользователем - ошибка 401")
    public void getOrderListOfUnauthorizedUserError() {
        ValidatableResponse response = orderForBurgerService
                .getOrderListOfUnauthorizedUser();

        response.assertThat()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo(UNAUTHORIZED_USER_MESSAGE));
    }
}

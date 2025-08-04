package service;

import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.RestAssured.given;

public class OrderForBurgerService {

    private static final String BASE_URL = "https://stellarburgers.nomoreparties.site/";
    private static final String CREATE_ORDER_URL_PATH = "/api/orders";
    private static final String GET_USER_ORDERS_URL_PATH = "/api/orders";

    private static final RequestSpecification REQUEST_SPECIFICATION = new RequestSpecBuilder()
            .setBaseUri(BASE_URL)
            .addHeader("Content-type", "application/json")
            .log(LogDetail.ALL)
            .addFilter(new AllureRestAssured())
            .build();

    private static final ResponseSpecification RESPONSE_SPECIFICATION = new ResponseSpecBuilder()
            .log(LogDetail.ALL)
            .build();

    @Step("Создать заказ авторизованным пользователем")
    public ValidatableResponse createOrderAuthorizedUser(String authToken, Order order) {
        return given()
                .spec(REQUEST_SPECIFICATION)
                .header("Authorization", authToken)
                .body(order)
                .post(CREATE_ORDER_URL_PATH)
                .then()
                .spec(RESPONSE_SPECIFICATION);
    }

    @Step("Создать заказ неавторизованным пользователем")
    public ValidatableResponse createOrderUnauthorizedUser(Order order) {
        return given()
                .spec(REQUEST_SPECIFICATION)
                .body(order)
                .post(CREATE_ORDER_URL_PATH)
                .then()
                .spec(RESPONSE_SPECIFICATION);
    }

    @Step("Получить список заказов авторизованного пользователя")
    public ValidatableResponse getOrderListOfAuthorizedUser(String authToken) {
        return given()
                .spec(REQUEST_SPECIFICATION)
                .header("Authorization", authToken)
                .get(GET_USER_ORDERS_URL_PATH)
                .then()
                .spec(RESPONSE_SPECIFICATION);
    }

    @Step("Получить список заказов неавторизованным пользователем")
    public ValidatableResponse getOrderListOfUnauthorizedUser() {
        return given()
                .spec(REQUEST_SPECIFICATION)
                .get(GET_USER_ORDERS_URL_PATH)
                .then()
                .spec(RESPONSE_SPECIFICATION);
    }
}

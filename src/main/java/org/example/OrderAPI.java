package org.example;

import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class OrderAPI {
    private static final String ORDER_ENDPOINT = "/api/orders";

    @Step("Создание заказа авторизованным пользователем")
    public Response createOrder(String token, CreateOrderRequest request) {
        return given()
                .header("Authorization", "Bearer" + token)
                .contentType(ContentType.JSON)
                .body(request)
                .post(ORDER_ENDPOINT)
                .then()
                .extract().response();
    }

    @Step("Создание заказа неавторизованным пользователем")
    public Response createOrderWithoutAuth(CreateOrderRequest request) {
        return given()
                .contentType(ContentType.JSON)
                .body(request)
                .post(ORDER_ENDPOINT)
                .then()
                .extract().response();
    }

    @Step("Получение списка заказов авторизованного пользователя")
    public Response getUserOrders(String token) {
        return given()
                .header("Authorization", token)
                .get(ORDER_ENDPOINT)
                .then()
                .extract().response();
    }

    @Step("Получение списка заказов неавторизованного пользователя")
    public Response getUserOrdersWithoutAuth() {
        return given()
                .get(ORDER_ENDPOINT)
                .then()
                .extract().response();
    }
}
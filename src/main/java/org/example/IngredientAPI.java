package org.example;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;


public class IngredientAPI {
    private static final String INGREDIENTS_ENDPOINT = "/api/ingredients";

    @Step("Получение ID первого ингредиента")
    public String getFirstIngredientId() {
        Response response = RestAssured.given()
                .contentType(ContentType.JSON)
                .get(INGREDIENTS_ENDPOINT)
                .then()
                .statusCode(200)
                .extract().response();

        return response.path("data[0]._id");
    }
}

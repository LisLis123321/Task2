import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import io.restassured.response.Response;
import org.example.CreateOrderRequest;
import org.example.RegisterUserRequest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class CreateOrderTest extends BaseTest {

    @Test
    @DisplayName("Создание заказа авторизованным пользователем")
    public void createOrderWhenAuthorized() {
        RegisterUserRequest registerRequest = new RegisterUserRequest(randomEmail(), randomPassword(), randomName());
        Response registerResponse = userApi.registerUser(registerRequest);
        registerResponse.then().statusCode(200);
        this.token = registerResponse.path("accessToken");

        String ingredientId = ingredientApi.getFirstIngredientId();
        CreateOrderRequest request = new CreateOrderRequest(Collections.singletonList(ingredientId));

        Response response = orderApi.createOrder(this.token, request);

        String name = response.path("name");
        Integer orderNumber = response.path("order.number");

        response.then().statusCode(200);
        response.then().assertThat().body("success",equalTo(true));
        assertThat(name).isNotEmpty();
        assertThat(orderNumber).isNotZero();
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    public void createOrderWhenNotAuthorized() {
        String ingredientId = ingredientApi.getFirstIngredientId();
        CreateOrderRequest request = new CreateOrderRequest(Collections.singletonList(ingredientId));

        Response response = orderApi.createOrderWithoutAuth(request);

        Boolean success = response.path("success");
        Integer orderNumber = response.path("order.number");

        assertThat(success).isTrue();
        assertThat(orderNumber).isNotZero();
    }


    @ParameterizedTest()
    @CsvSource({
            "'', 400",
            "'60d3b41abdacab0026a733c6,6096466e4dc916e00276b2870', 500"
    })

    @DisplayName("Создание заказа без ингредиентов (с авторизацией) и с некорректным id ингредиента")
    public void createOrderNegativeScenarios(String ingredientsString, int expectedStatus) {

        RegisterUserRequest registerRequest = new RegisterUserRequest(randomEmail(), randomPassword(), randomName());
        Response registerResponse = userApi.registerUser(registerRequest);
        registerResponse.then().statusCode(200);
        this.token = registerResponse.path("accessToken");

        List<String> ingredientsList;
        if (ingredientsString == null || ingredientsString.isEmpty()) {
            ingredientsList = Collections.emptyList();
        } else {
            ingredientsList = Arrays.asList(ingredientsString.split(","));
        }

        CreateOrderRequest request = new CreateOrderRequest(ingredientsList);
        Response response = orderApi.createOrder(this.token, request);

        response.then().statusCode(expectedStatus);

    }
}
import io.restassured.response.Response;
import org.example.CreateOrderRequest;
import org.example.RegisterUserRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.util.Collections;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;

public class GetUserOrdersTest extends BaseTest {


    @Test
    @DisplayName("Получение списка заказов у авторизованного пользователя")
    public void getUserOrdersWhenAuthorized() {
        RegisterUserRequest registerRequest = new RegisterUserRequest(randomEmail(), randomPassword(), randomName());
        Response registerResponse = userApi.registerUser(registerRequest);
        registerResponse.then().statusCode(200);
        this.token = registerResponse.path("accessToken");

        String ingredientId = ingredientApi.getFirstIngredientId();
        CreateOrderRequest orderRequest = new CreateOrderRequest(Collections.singletonList(ingredientId));

        Response order1Response = orderApi.createOrder(this.token, orderRequest);
        order1Response.then().statusCode(200);
        Integer firstOrderNumber = order1Response.path("order.number");

        Response order2Response = orderApi.createOrder(this.token, orderRequest);
        order2Response.then().statusCode(200);
        Integer secondOrderNumber = order2Response.path("order.number");

        Response ordersResponse = orderApi.getUserOrders(this.token);

        ordersResponse.then()
                .statusCode(200)
                .body("success", is(true));

        List<Integer> orderNumbers = ordersResponse.jsonPath().getList("orders.number");
        assertThat(orderNumbers).contains(firstOrderNumber, secondOrderNumber);
    }

    @Test
    @DisplayName("Получение списка заказов у неавторизованного пользователя")
    public void getUserOrdersWhenNotAuthorized() {
        Response response = orderApi.getUserOrdersWithoutAuth();


        Boolean success = response.path("success");
        String message = response.path("message");

        response.then()
                .statusCode(401);
        assertThat(success).isFalse();
        assertThat(message).isEqualTo("You should be authorised");


    }
}

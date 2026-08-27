import io.qameta.allure.Step;
import io.restassured.RestAssured;
import org.example.IngredientAPI;
import org.example.OrderAPI;
import org.example.UserAPI;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.util.UUID;

public class BaseTest {

    protected String token;

    protected final UserAPI userApi = new UserAPI();
    protected final IngredientAPI ingredientApi = new IngredientAPI();
    protected final OrderAPI orderApi = new OrderAPI();

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-stellarburgers.education-services.ru";
    }

    protected String randomEmail() {
        return "autotest-" + UUID.randomUUID().toString().substring(0, 8) + "@yandex.ru";
    }

    protected String randomName() {
        return "User_" + UUID.randomUUID().toString().substring(0, 5);
    }

    protected String randomPassword() {
        return "pass_" + UUID.randomUUID().toString().substring(0, 8);
    }

    @AfterEach
    @Step("Удаление пользователя после теста")
    public void cleanupUser() {
        if (token != null) {
            userApi.deleteUser(token).then().statusCode(202);
        }
    }
}

import io.restassured.response.Response;
import org.example.RegisterUserRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;

public class CreateUserTest extends BaseTest {


    @Test
    @DisplayName("Создание пользователя")
    public void createUniqueUser() {
        RegisterUserRequest request = new RegisterUserRequest(randomEmail(), randomPassword(), randomName());

        Response response = userApi.registerUser(request);

        response.then().statusCode(200);
        this.token = response.path("accessToken");

        Boolean success = response.path("success");
        String responseName = response.path("user.name");
        String responseEmail = response.path("user.email");

        assertThat(success).isTrue();
        assertThat(responseName).isNotEmpty();
        assertThat(responseEmail).isNotEmpty();
    }


    @Test
    @DisplayName("Попытка создания уже зарегистрированного пользователя")
    public void createUserWhoIsAlreadyRegistered() {
        RegisterUserRequest request = new RegisterUserRequest(randomEmail(), randomPassword(), randomName());


        Response firstUser = userApi.registerUser(request);
        firstUser.then().statusCode(200);
        this.token = firstUser.path("accessToken");

        Response secondUser = userApi.registerUser(request);

        secondUser.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", is("User already exists"));
    }



    @ParameterizedTest(name = "Отсутствует обязательное поле")
    @CsvSource(value = {
            "null, 'pass123', 'John'",
            "'test@mail.com', null, 'John'",
            "'test@mail.com', 'pass123', null"
    }, nullValues = "null")
    @DisplayName("Создание пользователя без одного из обязательных полей")
    public void createUserWithoutOneRequiredField(String email, String password, String name) {


        RegisterUserRequest request = new RegisterUserRequest(email, password, name);

        Response response = userApi.registerUser(request);

        response.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", is("Email, password and name are required fields"));

    }
}

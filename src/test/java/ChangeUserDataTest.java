
import io.restassured.response.Response;
import org.example.RegisterUserRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;


public class ChangeUserDataTest extends BaseTest {
    @Test
    @DisplayName("Изменение данных у авторизованного пользователя")
    public void changeClientDataWhenAuthorized() {
        RegisterUserRequest registerRequest = new RegisterUserRequest(randomEmail(), randomPassword(), randomName());
        Response registerResponse = userApi.registerUser(registerRequest);

        registerResponse.then().statusCode(200);

        this.token = registerResponse.path("accessToken");
        System.out.println("ПОЛУЧЕННЫЙ ТОКЕН: " + this.token);

        String newEmail = randomEmail();
        String newName = randomName();

        Response response = userApi.changeUserData(this.token, newEmail, newName);

        Boolean success = response.path("success");
        String email = response.path("user.email");
        String name = response.path("user.name");

        assertThat(email).isEqualTo(newEmail);
        assertThat(name).isEqualTo(newName);
        assertThat(success).isTrue();
    }

    @Test
    @DisplayName("Изменение данных у неавторизованного пользователя")
    public void changeClientDataWhenNotAuthorized() {
        String newEmail = randomEmail();
        String newName = randomName();

        Response response = userApi.changeUserDataWithoutAuth(newEmail, newName);

        response.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", is("You should be authorised"));
    }

}

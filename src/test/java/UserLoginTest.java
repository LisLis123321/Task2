
import io.restassured.response.Response;
import org.example.LoginUserRequest;
import org.example.RegisterUserRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.hamcrest.Matchers.*;

public class UserLoginTest extends BaseTest {


    @Test
    @DisplayName("Логин по зарегистрированным пользователем")
    public void loginOnCreateUser() {
        RegisterUserRequest registerRequest = new RegisterUserRequest(randomEmail(), randomPassword(), randomName());
        Response registerResponse = userApi.registerUser(registerRequest);
        registerResponse.then().statusCode(200);
        this.token = registerResponse.path("accessToken");

        LoginUserRequest loginRequest = new LoginUserRequest(registerRequest.getEmail(), registerRequest.getPassword());
        Response loginResponse = userApi.loginUser(loginRequest);

        loginResponse.then()
                .statusCode(200)
                .body("success", is(true))
                .body("user.email", is(registerRequest.getEmail()))
                .body("user.name", is(registerRequest.getName()));
    }


    @ParameterizedTest(name = "Некорректные данные")
    @ValueSource(strings = {"Неверный пароль", "Неверный email"})
    @DisplayName("Логин с некорректными логином или паролем")
    public void loginWithIncorrectLoginOrPassword(String testCase) {
        String validEmail = randomEmail();
        String validPassword = randomPassword();
        RegisterUserRequest registerRequest = new RegisterUserRequest(validEmail, validPassword, randomName());

        Response registerResponse = userApi.registerUser(registerRequest);
        registerResponse.then().statusCode(200);
        this.token = registerResponse.path("accessToken");

        String loginEmail = "Неверный email".equals(testCase) ? "fake-email@test.com" : validEmail;
        String loginPassword = "Неверный пароль".equals(testCase) ? "wrong-password-123" : validPassword;

        LoginUserRequest loginRequest = new LoginUserRequest(loginEmail, loginPassword);
        Response loginResponse = userApi.loginUser(loginRequest);

        loginResponse.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", is("email or password are incorrect"));
    }
}

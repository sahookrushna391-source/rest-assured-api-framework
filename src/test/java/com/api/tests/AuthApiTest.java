package com.api.tests;

import com.api.framework.base.BaseTest;
import com.api.framework.clients.AuthApiClient;
import com.api.framework.config.ConfigManager;
import com.api.framework.models.request.LoginRequest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("API Authentication")
@Feature("Login & Registration")
public class AuthApiTest extends BaseTest {

    private AuthApiClient authClient;

    @BeforeClass
    public void setup() {
        authClient = new AuthApiClient();
    }

    @Test(description = "POST /login — valid credentials should return a token",
          groups = {"smoke", "regression"})
    @Story("Login")
    @Severity(SeverityLevel.BLOCKER)
    public void shouldReturnTokenForValidCredentials() {
        LoginRequest request = LoginRequest.builder()
                .email(ConfigManager.getInstance().authEmail())
                .password(ConfigManager.getInstance().authPassword())
                .build();

        Response response = authClient.login(request);

        assertThat(response.getStatusCode()).as("Status code").isEqualTo(200);
        assertThat(response.jsonPath().getString("token"))
                .as("Token should not be blank")
                .isNotBlank();
        assertThat(response.getTime())
                .as("Response time should be under 3000ms")
                .isLessThan(ConfigManager.getInstance().maxResponseTime());
    }

    @Test(description = "POST /login — invalid password should return 400 with error message",
          dataProvider = "invalidCredentials",
          groups = {"smoke", "regression"})
    @Story("Login Negative")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldReturn400ForInvalidCredentials(String email, String password, String expectedError) {
        LoginRequest request = LoginRequest.builder()
                .email(email)
                .password(password)
                .build();

        Response response = authClient.login(request);

        assertThat(response.getStatusCode()).as("Status code").isEqualTo(400);
        assertThat(response.jsonPath().getString("error"))
                .as("Error message")
                .containsIgnoringCase(expectedError);
    }

    @Test(description = "POST /login — missing password field should return 400",
          groups = {"regression"})
    @Story("Login Negative")
    @Severity(SeverityLevel.NORMAL)
    public void shouldReturn400ForMissingPassword() {
        LoginRequest request = LoginRequest.builder()
                .email(ConfigManager.getInstance().authEmail())
                .build();

        Response response = authClient.login(request);

        assertThat(response.getStatusCode()).as("Status code").isEqualTo(400);
        assertThat(response.jsonPath().getString("error")).isNotBlank();
    }

    @Test(description = "POST /register — known email should return token",
          groups = {"regression"})
    @Story("Registration")
    @Severity(SeverityLevel.NORMAL)
    public void shouldRegisterWithKnownEmail() {
        LoginRequest request = LoginRequest.builder()
                .email("eve.holt@reqres.in")
                .password("pistol")
                .build();

        Response response = authClient.register(request);

        assertThat(response.getStatusCode()).as("Status code").isEqualTo(200);
        assertThat(response.jsonPath().getString("token")).isNotBlank();
    }

    @Test(description = "POST /register — unknown email should return 400",
          groups = {"regression"})
    @Story("Registration Negative")
    @Severity(SeverityLevel.NORMAL)
    public void shouldReturn400ForUnknownEmailOnRegister() {
        LoginRequest request = LoginRequest.builder()
                .email("unknown@email.com")
                .password("password123")
                .build();

        Response response = authClient.register(request);

        assertThat(response.getStatusCode()).as("Status code").isEqualTo(400);
        assertThat(response.jsonPath().getString("error")).isNotBlank();
    }

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][]{
            {"peter@klaven.com",  "wrongpassword", "user not found"},
            {"invalid@test.com",  "anypassword",   "user not found"},
        };
    }
}

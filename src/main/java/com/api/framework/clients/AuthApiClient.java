package com.api.framework.clients;

import com.api.framework.base.BaseApi;
import com.api.framework.models.request.LoginRequest;
import com.api.framework.models.response.LoginResponse;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static io.restassured.RestAssured.given;

public class AuthApiClient extends BaseApi {

    private static final Logger log = LogManager.getLogger(AuthApiClient.class);
    private static final String LOGIN_ENDPOINT   = "/login";
    private static final String REGISTER_ENDPOINT = "/register";

    @Step("POST /login — email: {request.email}")
    public Response login(LoginRequest request) {
        log.info("Logging in with email: {}", request.getEmail());
        return given()
                .spec(getRequestSpec())
                .body(request)
                .when()
                .post(LOGIN_ENDPOINT)
                .then()
                .extract()
                .response();
    }

    @Step("POST /login — valid admin credentials")
    public String loginAndGetToken() {
        LoginRequest request = LoginRequest.builder()
                .email(config.authEmail())
                .password(config.authPassword())
                .build();

        String token = login(request)
                .then()
                .statusCode(200)
                .extract()
                .as(LoginResponse.class)
                .getToken();

        log.info("Token obtained: {}***", token.substring(0, Math.min(6, token.length())));
        return token;
    }

    @Step("POST /register — email: {request.email}")
    public Response register(LoginRequest request) {
        log.info("Registering user: {}", request.getEmail());
        return given()
                .spec(getRequestSpec())
                .body(request)
                .when()
                .post(REGISTER_ENDPOINT)
                .then()
                .extract()
                .response();
    }
}

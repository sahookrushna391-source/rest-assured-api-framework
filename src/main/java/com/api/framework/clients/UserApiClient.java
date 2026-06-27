package com.api.framework.clients;

import com.api.framework.base.BaseApi;
import com.api.framework.models.request.UserRequest;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static io.restassured.RestAssured.given;

public class UserApiClient extends BaseApi {

    private static final Logger log = LogManager.getLogger(UserApiClient.class);
    private static final String USERS_ENDPOINT = "/users";

    // ── READ ─────────────────────────────────────────────────────

    @Step("GET /users?page={page} — list users on page {page}")
    public Response getAllUsers(int page) {
        log.info("Fetching users — page: {}", page);
        return given()
                .spec(getRequestSpec())
                .queryParam("page", page)
                .when()
                .get(USERS_ENDPOINT)
                .then()
                .extract()
                .response();
    }

    @Step("GET /users/{userId} — get user by ID")
    public Response getUserById(int userId) {
        log.info("Fetching user by ID: {}", userId);
        return given()
                .spec(getRequestSpec())
                .pathParam("id", userId)
                .when()
                .get(USERS_ENDPOINT + "/{id}")
                .then()
                .extract()
                .response();
    }

    // ── CREATE ───────────────────────────────────────────────────

    @Step("POST /users — create user: {request.name}")
    public Response createUser(UserRequest request) {
        log.info("Creating user: name={}, job={}", request.getName(), request.getJob());
        return given()
                .spec(getRequestSpec())
                .body(request)
                .when()
                .post(USERS_ENDPOINT)
                .then()
                .extract()
                .response();
    }

    // ── UPDATE (full) ─────────────────────────────────────────────

    @Step("PUT /users/{userId} — full update user")
    public Response updateUserPut(int userId, UserRequest request) {
        log.info("PUT update user ID: {}", userId);
        return given()
                .spec(getRequestSpec())
                .pathParam("id", userId)
                .body(request)
                .when()
                .put(USERS_ENDPOINT + "/{id}")
                .then()
                .extract()
                .response();
    }

    // ── UPDATE (partial) ──────────────────────────────────────────

    @Step("PATCH /users/{userId} — partial update user")
    public Response updateUserPatch(int userId, UserRequest request) {
        log.info("PATCH update user ID: {}", userId);
        return given()
                .spec(getRequestSpec())
                .pathParam("id", userId)
                .body(request)
                .when()
                .patch(USERS_ENDPOINT + "/{id}")
                .then()
                .extract()
                .response();
    }

    // ── DELETE ───────────────────────────────────────────────────

    @Step("DELETE /users/{userId} — delete user")
    public Response deleteUser(int userId) {
        log.info("Deleting user ID: {}", userId);
        return given()
                .spec(getRequestSpec())
                .pathParam("id", userId)
                .when()
                .delete(USERS_ENDPOINT + "/{id}")
                .then()
                .extract()
                .response();
    }
}

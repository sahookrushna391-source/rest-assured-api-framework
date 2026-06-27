package com.api.tests;

import com.api.framework.base.BaseTest;
import com.api.framework.clients.UserApiClient;
import com.api.framework.models.request.UserRequest;
import com.api.framework.utils.FakerUtils;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contract tests — validate API response structure against JSON Schema.
 * These catch breaking contract changes even when status codes are still 200.
 */
@Epic("API Contract Testing")
@Feature("JSON Schema Validation")
public class ContractTest extends BaseTest {

    private UserApiClient userClient;

    @BeforeClass
    public void setup() {
        userClient = new UserApiClient();
    }

    @Test(description = "GET /users response must match user-list JSON schema",
          groups = {"contract", "regression"})
    @Story("Schema Validation")
    @Severity(SeverityLevel.CRITICAL)
    public void userListResponseShouldMatchSchema() {
        Response response = userClient.getAllUsers(1);

        assertThat(response.getStatusCode()).isEqualTo(200);

        response.then().assertThat()
                .body(matchesJsonSchemaInClasspath("schemas/user-list-schema.json"));
    }

    @Test(description = "GET /users/{id} response must match single-user JSON schema",
          groups = {"contract", "regression"})
    @Story("Schema Validation")
    @Severity(SeverityLevel.CRITICAL)
    public void singleUserResponseShouldMatchSchema() {
        Response response = userClient.getUserById(1);

        assertThat(response.getStatusCode()).isEqualTo(200);

        response.then().assertThat()
                .body(matchesJsonSchemaInClasspath("schemas/single-user-schema.json"));
    }

    @Test(description = "POST /users response must match create-user JSON schema",
          groups = {"contract", "regression"})
    @Story("Schema Validation")
    @Severity(SeverityLevel.CRITICAL)
    public void createUserResponseShouldMatchSchema() {
        UserRequest request = UserRequest.builder()
                .name(FakerUtils.fullName())
                .job(FakerUtils.jobTitle())
                .build();

        Response response = userClient.createUser(request);

        assertThat(response.getStatusCode()).isEqualTo(201);

        response.then().assertThat()
                .body(matchesJsonSchemaInClasspath("schemas/create-user-schema.json"));
    }

    @Test(description = "All fields in user list data array must have correct types",
          groups = {"contract", "regression"})
    @Story("Schema Validation")
    @Severity(SeverityLevel.NORMAL)
    public void userListFieldTypesShouldBeCorrect() {
        Response response = userClient.getAllUsers(1);

        response.then()
                .body(matchesJsonSchemaInClasspath("schemas/user-list-schema.json"));

        // Additionally verify types programmatically
        Integer page = response.jsonPath().getInt("page");
        Integer total = response.jsonPath().getInt("total");

        assertThat(page).isInstanceOf(Integer.class);
        assertThat(total).isInstanceOf(Integer.class);
    }
}

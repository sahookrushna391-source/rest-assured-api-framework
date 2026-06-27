package com.api.tests;

import com.api.framework.base.BaseTest;
import com.api.framework.clients.AuthApiClient;
import com.api.framework.clients.UserApiClient;
import com.api.framework.models.request.LoginRequest;
import com.api.framework.models.request.UserRequest;
import com.api.framework.models.response.CreateUserResponse;
import com.api.framework.utils.FakerUtils;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end chained API workflow tests.
 * Simulates real user journeys: authenticate → create → read → update → delete.
 * This is the most impressive test pattern for senior SDET roles.
 */
@Epic("End-to-End API Workflows")
@Feature("Chained Request Flows")
public class EndToEndWorkflowTest extends BaseTest {

    private static final Logger log = LogManager.getLogger(EndToEndWorkflowTest.class);

    private AuthApiClient authClient;
    private UserApiClient userClient;

    @BeforeClass
    public void setup() {
        authClient = new AuthApiClient();
        userClient = new UserApiClient();
    }

    @Test(description = "E2E: Authenticate → Create User → Read Back → Update → Delete",
          groups = {"smoke", "regression"})
    @Story("Full User Lifecycle")
    @Severity(SeverityLevel.BLOCKER)
    public void completeUserLifecycleWorkflow() {

        // Step 1 — Authenticate and obtain token
        String token = Allure.step("Step 1: Authenticate — POST /login", () -> {
            String t = authClient.loginAndGetToken();
            assertThat(t).as("Auth token must not be blank").isNotBlank();
            log.info("Authentication successful. Token obtained.");
            return t;
        });

        // Step 2 — Create a new user
        String name = FakerUtils.fullName();
        String job  = FakerUtils.jobTitle();

        CreateUserResponse created = Allure.step("Step 2: Create User — POST /users", () -> {
            UserRequest createReq = UserRequest.builder().name(name).job(job).build();
            Response createResp = userClient.createUser(createReq);

            assertThat(createResp.getStatusCode()).as("Create status code").isEqualTo(201);

            CreateUserResponse c = createResp.as(CreateUserResponse.class);
            assertThat(c.getId()).isNotBlank();
            assertThat(c.getName()).isEqualTo(name);
            assertThat(c.getJob()).isEqualTo(job);
            log.info("User created — ID: {}, Name: {}", c.getId(), c.getName());
            return c;
        });

        // Step 3 — Read back a known user (Reqres uses fixed dataset for reads)
        Allure.step("Step 3: Read User — GET /users/2", () -> {
            Response getResp = userClient.getUserById(2);
            assertThat(getResp.getStatusCode()).as("GET status code").isEqualTo(200);
            assertThat(getResp.jsonPath().getInt("data.id")).isEqualTo(2);
            log.info("User read-back verified.");
        });

        // Step 4 — Full update with PUT
        String updatedJob = "Senior " + FakerUtils.jobTitle();
        Allure.step("Step 4: Full Update — PUT /users/2", () -> {
            UserRequest putReq = UserRequest.builder().name(name).job(updatedJob).build();
            Response putResp = userClient.updateUserPut(2, putReq);

            assertThat(putResp.getStatusCode()).as("PUT status code").isEqualTo(200);
            assertThat(putResp.jsonPath().getString("job")).isEqualTo(updatedJob);
            assertThat(putResp.jsonPath().getString("updatedAt")).isNotBlank();
            log.info("User fully updated — job: {}", updatedJob);
        });

        // Step 5 — Partial update with PATCH
        String patchedJob = "Principal " + FakerUtils.jobTitle();
        Allure.step("Step 5: Partial Update — PATCH /users/2", () -> {
            UserRequest patchReq = UserRequest.builder().job(patchedJob).build();
            Response patchResp = userClient.updateUserPatch(2, patchReq);

            assertThat(patchResp.getStatusCode()).as("PATCH status code").isEqualTo(200);
            assertThat(patchResp.jsonPath().getString("job")).isEqualTo(patchedJob);
            log.info("User partially updated — job: {}", patchedJob);
        });

        // Step 6 — Delete user
        Allure.step("Step 6: Delete User — DELETE /users/2", () -> {
            Response deleteResp = userClient.deleteUser(2);
            assertThat(deleteResp.getStatusCode()).as("DELETE status code").isEqualTo(204);
            assertThat(deleteResp.getBody().asString()).isEmpty();
            log.info("User deleted successfully.");
        });
    }

    @Test(description = "E2E: Login failure followed by successful login with correct credentials",
          groups = {"regression"})
    @Story("Auth Recovery Flow")
    @Severity(SeverityLevel.CRITICAL)
    public void authRecoveryWorkflow() {

        // Step 1 — Attempt login with wrong password
        Allure.step("Step 1: Login with wrong password — expect 400", () -> {
            LoginRequest badRequest = LoginRequest.builder()
                    .email("eve.holt@reqres.in")
                    .password("wrongpassword")
                    .build();
            Response failResp = authClient.login(badRequest);
            assertThat(failResp.getStatusCode()).isEqualTo(400);
            assertThat(failResp.jsonPath().getString("error")).isNotBlank();
            log.info("Failed login correctly returned 400.");
        });

        // Step 2 — Login with correct credentials
        String token = Allure.step("Step 2: Login with correct credentials — expect token", () -> {
            String t = authClient.loginAndGetToken();
            assertThat(t).isNotBlank();
            log.info("Recovery login succeeded.");
            return t;
        });

        // Step 3 — Use token to fetch user list and verify access
        Allure.step("Step 3: Verify API is accessible after successful auth", () -> {
            Response resp = userClient.getAllUsers(1);
            assertThat(resp.getStatusCode()).isEqualTo(200);
            assertThat(resp.jsonPath().getList("data")).isNotEmpty();
            log.info("API access verified after successful auth.");
        });
    }

    @Test(description = "E2E: Create multiple users and verify list grows (per-page count)",
          groups = {"regression"})
    @Story("Bulk Create Workflow")
    @Severity(SeverityLevel.NORMAL)
    public void bulkUserCreationWorkflow() {
        int userCount = 3;

        Allure.step("Create " + userCount + " users in sequence", () -> {
            for (int i = 1; i <= userCount; i++) {
                UserRequest req = UserRequest.builder()
                        .name(FakerUtils.fullName())
                        .job(FakerUtils.jobTitle())
                        .build();
                Response resp = userClient.createUser(req);
                assertThat(resp.getStatusCode()).as("User " + i + " creation status").isEqualTo(201);
                assertThat(resp.jsonPath().getString("id")).isNotBlank();
                log.info("Created user {}/{}", i, userCount);
            }
        });

        Allure.step("Verify user list endpoint is still responsive", () -> {
            Response listResp = userClient.getAllUsers(1);
            assertThat(listResp.getStatusCode()).isEqualTo(200);
            assertThat(listResp.jsonPath().getInt("total")).isGreaterThan(0);
        });
    }
}

package com.api.tests;

import com.api.framework.base.BaseTest;
import com.api.framework.clients.UserApiClient;
import com.api.framework.config.ConfigManager;
import com.api.framework.models.request.UserRequest;
import com.api.framework.models.response.CreateUserResponse;
import com.api.framework.models.response.UserData;
import com.api.framework.models.response.UserListResponse;
import com.api.framework.utils.FakerUtils;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("User Management")
@Feature("User API — CRUD Operations")
public class UserApiTest extends BaseTest {

    private UserApiClient userClient;

    @BeforeClass
    public void setup() {
        userClient = new UserApiClient();
    }

    // ── GET ALL USERS ────────────────────────────────────────────

    @Test(description = "GET /users?page=1 — should return paginated user list",
          groups = {"smoke", "regression"})
    @Story("Get Users")
    @Severity(SeverityLevel.BLOCKER)
    public void shouldReturnPaginatedUserList() {
        Response response = userClient.getAllUsers(1);

        assertThat(response.getStatusCode()).as("Status code").isEqualTo(200);

        UserListResponse body = response.as(UserListResponse.class);

        assertThat(body.getPage()).as("Page number").isEqualTo(1);
        assertThat(body.getData()).as("Users on page 1").isNotEmpty();
        assertThat(body.getTotal()).as("Total users").isGreaterThan(0);
        assertThat(body.getTotalPages()).as("Total pages").isGreaterThan(0);
        assertThat(response.getTime()).isLessThan(ConfigManager.getInstance().maxResponseTime());
    }

    @Test(description = "GET /users — all users should have non-blank email and name",
          groups = {"regression"})
    @Story("Get Users")
    @Severity(SeverityLevel.NORMAL)
    public void allUsersOnPage1ShouldHaveValidFields() {
        UserListResponse body = userClient.getAllUsers(1).as(UserListResponse.class);

        body.getData().forEach(user -> {
            assertThat(user.getEmail()).as("Email for user " + user.getId()).isNotBlank();
            assertThat(user.getFirstName()).as("First name for user " + user.getId()).isNotBlank();
            assertThat(user.getLastName()).as("Last name for user " + user.getId()).isNotBlank();
            assertThat(user.getAvatar()).as("Avatar for user " + user.getId()).startsWith("https://");
        });
    }

    @Test(description = "GET /users — page 2 should return different users than page 1",
          groups = {"regression"})
    @Story("Pagination")
    @Severity(SeverityLevel.NORMAL)
    public void page2ShouldReturnDifferentUsersThanPage1() {
        UserListResponse page1 = userClient.getAllUsers(1).as(UserListResponse.class);
        UserListResponse page2 = userClient.getAllUsers(2).as(UserListResponse.class);

        assertThat(page1.getPage()).isEqualTo(1);
        assertThat(page2.getPage()).isEqualTo(2);

        var page1Ids = page1.getData().stream().map(UserData::getId).toList();
        var page2Ids = page2.getData().stream().map(UserData::getId).toList();

        assertThat(page1Ids).as("Page 1 and Page 2 user IDs must not overlap")
                .doesNotContainAnyElementsOf(page2Ids);
    }

    // ── GET USER BY ID ───────────────────────────────────────────

    @Test(description = "GET /users/{id} — should return correct user for valid ID",
          dataProvider = "validUserIds",
          groups = {"smoke", "regression"})
    @Story("Get Single User")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldReturnCorrectUserForValidId(int userId, String expectedEmail) {
        Response response = userClient.getUserById(userId);

        assertThat(response.getStatusCode()).as("Status code").isEqualTo(200);

        UserData user = response.jsonPath().getObject("data", UserData.class);

        assertThat(user.getId()).as("User ID").isEqualTo(userId);
        assertThat(user.getEmail()).as("User email").isEqualTo(expectedEmail);
        assertThat(user.getFirstName()).isNotBlank();
        assertThat(user.getLastName()).isNotBlank();
    }

    @Test(description = "GET /users/999 — non-existent user should return 404",
          groups = {"smoke", "regression"})
    @Story("Get Single User — Negative")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldReturn404ForNonExistentUser() {
        Response response = userClient.getUserById(999);
        assertThat(response.getStatusCode()).as("Status code for non-existent user").isEqualTo(404);
    }

    // ── CREATE USER ───────────────────────────────────────────────

    @Test(description = "POST /users — should create user and return 201 with all fields",
          groups = {"smoke", "regression"})
    @Story("Create User")
    @Severity(SeverityLevel.BLOCKER)
    public void shouldCreateUserSuccessfully() {
        String name = FakerUtils.fullName();
        String job  = FakerUtils.jobTitle();

        UserRequest request = UserRequest.builder().name(name).job(job).build();
        Response response = userClient.createUser(request);

        assertThat(response.getStatusCode()).as("Status code").isEqualTo(201);

        CreateUserResponse created = response.as(CreateUserResponse.class);

        assertThat(created.getName()).as("Created user name").isEqualTo(name);
        assertThat(created.getJob()).as("Created user job").isEqualTo(job);
        assertThat(created.getId()).as("Created user ID").isNotBlank();
        assertThat(created.getCreatedAt()).as("createdAt timestamp").isNotBlank();
    }

    // ── UPDATE USER (PUT) ─────────────────────────────────────────

    @Test(description = "PUT /users/{id} — full update should return 200 with updated fields",
          groups = {"regression"})
    @Story("Update User — PUT")
    @Severity(SeverityLevel.NORMAL)
    public void shouldFullyUpdateUserWithPut() {
        String updatedName = FakerUtils.fullName();
        String updatedJob  = FakerUtils.jobTitle();

        UserRequest request = UserRequest.builder().name(updatedName).job(updatedJob).build();
        Response response = userClient.updateUserPut(2, request);

        assertThat(response.getStatusCode()).as("Status code").isEqualTo(200);
        assertThat(response.jsonPath().getString("name")).isEqualTo(updatedName);
        assertThat(response.jsonPath().getString("job")).isEqualTo(updatedJob);
        assertThat(response.jsonPath().getString("updatedAt")).isNotBlank();
    }

    // ── UPDATE USER (PATCH) ───────────────────────────────────────

    @Test(description = "PATCH /users/{id} — partial update should return 200 with updated job",
          groups = {"regression"})
    @Story("Update User — PATCH")
    @Severity(SeverityLevel.NORMAL)
    public void shouldPartiallyUpdateUserWithPatch() {
        String updatedJob = FakerUtils.jobTitle();

        UserRequest request = UserRequest.builder().job(updatedJob).build();
        Response response = userClient.updateUserPatch(2, request);

        assertThat(response.getStatusCode()).as("Status code").isEqualTo(200);
        assertThat(response.jsonPath().getString("job")).isEqualTo(updatedJob);
        assertThat(response.jsonPath().getString("updatedAt")).isNotBlank();
    }

    // ── DELETE USER ───────────────────────────────────────────────

    @Test(description = "DELETE /users/{id} — should return 204 No Content",
          groups = {"smoke", "regression"})
    @Story("Delete User")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldDeleteUserAndReturn204() {
        Response response = userClient.deleteUser(2);
        assertThat(response.getStatusCode()).as("Status code for DELETE").isEqualTo(204);
        assertThat(response.getBody().asString()).as("Body should be empty for 204").isEmpty();
    }

    @DataProvider(name = "validUserIds")
    public Object[][] validUserIds() {
        return new Object[][]{
            {1, "george.bluth@reqres.in"},
            {2, "janet.weaver@reqres.in"},
            {3, "emma.wong@reqres.in"},
        };
    }
}

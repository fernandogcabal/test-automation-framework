package com.library.framework.api.users;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertFalse;

import com.library.framework.api.AuthenticatedApiTest;
import com.library.framework.config.ConfigManager;
import com.library.framework.models.dto.auth.AuthRequestRecord;
import com.library.framework.models.dto.users.UserRegisterRequestRecord;
import com.library.framework.models.dto.users.UserUpdateRequestRecord;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class UserApiTest extends AuthenticatedApiTest {

    // Each case breaks exactly one rule in the backend's ValidationUtil; the other
    // fields are valid and unique, so the case is rejected only for that one reason.
    @DataProvider(name = "invalidRegistrations")
    public Object[][] invalidRegistrations() {
        String suffix = Long.toString(System.nanoTime());
        String validUsername = "invalid_reg_" + suffix;
        String validEmail = "invalid-reg+" + suffix + "@example.test";
        String validPassword = "TestPassword123!";

        return new Object[][] {
                {"missing username", new UserRegisterRequestRecord(null, validEmail, validPassword)},
                {"empty username", new UserRegisterRequestRecord("", validEmail, validPassword)},
                {"username too short", new UserRegisterRequestRecord("ab", validEmail, validPassword)},
                {"username too long", new UserRegisterRequestRecord("a".repeat(51), validEmail, validPassword)},
                {"username with invalid characters",
                        new UserRegisterRequestRecord("bad user!", validEmail, validPassword)},
                {"missing email", new UserRegisterRequestRecord(validUsername, null, validPassword)},
                {"empty email", new UserRegisterRequestRecord(validUsername, "", validPassword)},
                {"invalid email format",
                        new UserRegisterRequestRecord(validUsername, "not-an-email", validPassword)},
                {"missing password", new UserRegisterRequestRecord(validUsername, validEmail, null)},
                {"empty password", new UserRegisterRequestRecord(validUsername, validEmail, "")},
                {"password too short", new UserRegisterRequestRecord(validUsername, validEmail, "Ab1!")},
                {"password without uppercase",
                        new UserRegisterRequestRecord(validUsername, validEmail, "testpassword123!")},
                {"password without digit",
                        new UserRegisterRequestRecord(validUsername, validEmail, "TestPassword!")}
        };
    }

    @Test(groups = "api", dataProvider = "invalidRegistrations")
    public void shouldRejectRegistrationWithInvalidData(
            String description, UserRegisterRequestRecord invalidPayload) {
        Response response = client.post("/api/users", invalidPayload);

        assertEquals(
                response.statusCode(),
                400,
                "Expected registration with " + description + " to be rejected: "
                        + response.asString());
    }

    @Test(groups = "api")
    public void shouldLoginUser() {
        String username = ConfigManager.getRequired("api.username");
        String password = ConfigManager.getRequired("api.password");
        Response loginResponse =
                client.post("/api/users/login", new AuthRequestRecord(username, password));

        assertEquals(
                loginResponse.statusCode(),
                200,
                "Logging in with the configured account failed: " + loginResponse.asString());
        String token = loginResponse.jsonPath().getString("token");
        assertNotNull(token, "Login response did not contain an authentication token");
        assertFalse(token.isBlank(), "Login returned an empty authentication token");
    }

    @Test(groups = "api")
    public void shouldNotLoginUser(){
        String username = "PelotuHuevoDuro";
        String password = "yayita.condorito";

        Response loginResponse =
                client.post("/api/users/login", new AuthRequestRecord(username, password));

        assertEquals(loginResponse.statusCode(),
                401,
                "Login failed with HTTP " + loginResponse.statusCode());
    }

    @Test(groups = "api")
    public void shouldGetCurrentUser() {
        Response userResponse = client.get("/api/users/me");
        assertEquals(
                userResponse.statusCode(),
                200,
                "Fetching the authenticated user failed: " + userResponse.asString());
        assertEquals(
                userResponse.jsonPath().getString("username"),
                ConfigManager.getRequired("api.username"),
                "Current-user endpoint returned an unexpected username");
    }

    @Test(groups = "api")
    public void shouldUpdateUser() {
        Response currentUserResponse = client.get("/api/users/me");
        assertEquals(
                currentUserResponse.statusCode(),
                200,
                "Fetching profile before update failed: " + currentUserResponse.asString());
        String originalUsername = currentUserResponse.jsonPath().getString("username");
        String originalEmail = currentUserResponse.jsonPath().getString("email");
        assertNotNull(originalUsername, "Current-user response did not contain a username");
        assertNotNull(originalEmail, "Current-user response did not contain an email");

        String password = ConfigManager.getRequired("api.password");
        String updatedEmail = "api-test+" + System.nanoTime() + "@example.test";
        try {
            UserUpdateRequestRecord updatePayload =
                    new UserUpdateRequestRecord(originalUsername, updatedEmail, password);
            Response updateResponse = client.put("/api/users/me", updatePayload);
            assertEquals(
                    updateResponse.statusCode(),
                    200,
                    "Updating the user profile failed: " + updateResponse.asString());
            assertEquals(updateResponse.jsonPath().getString("username"), originalUsername);
            assertEquals(updateResponse.jsonPath().getString("email"), updatedEmail);
        } finally {
            UserUpdateRequestRecord restorePayload =
                    new UserUpdateRequestRecord(originalUsername, originalEmail, password);
            Response restoreResponse = client.put("/api/users/me", restorePayload);
            assertEquals(
                    restoreResponse.statusCode(),
                    200,
                    "Restoring the original user profile failed: " + restoreResponse.asString());
        }
    }
}

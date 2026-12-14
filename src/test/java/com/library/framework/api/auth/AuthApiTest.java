package com.library.framework.api.auth;

import com.library.framework.api.ApiClient;
import com.library.framework.config.ConfigManager;
import com.library.framework.models.dto.books.CreateBookRequestRecord;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.testng.Assert.assertEquals;

public class AuthApiTest {
    protected ApiClient client;

    @BeforeClass(alwaysRun = true)
    public void setUp(){
        client = new ApiClient(ConfigManager.getRequired("api.base.url"));
    }

    @Test(groups = "api")
    public void shouldRejectBookCreationWithoutAuthentication() {

        String title = "Test book " + System.nanoTime();
        CreateBookRequestRecord payload =
                new CreateBookRequestRecord(
                        title,
                        "Test Author",
                        Long.toString(System.currentTimeMillis()).substring(3),
                        "TO_READ",
                        "PHYSICAL",
                        true,
                        1L);

        Response response = client.post("/api/books", payload);
        assertEquals(response.statusCode(), 403,
                "Expected unauthenticated request to be rejected: " + response.asString());
    }

    @AfterMethod(alwaysRun = true)
    public void clearToken() {
        client.clearToken();
    }

    @DataProvider(name = "invalidJwts")
    public Object[][] invalidJwts() {
        return new Object[][] {
                {"malformed token", "not-a-valid-jwt"},
                {"forged signature", forgedJwt()}
        };
    }

    @Test(groups = "api", dataProvider = "invalidJwts")
    public void shouldRejectAccessWithInvalidJwt(String description, String token) {
        client.setToken(token);

        Response response = client.get("/api/books");

        assertEquals(response.statusCode(), 403,
                "Expected request with " + description + " to be rejected: " + response.asString());
    }

    // Builds a well-formed JWT (header.payload.signature) whose signature was not
    // produced with the server's secret, so it must fail signature verification.
    private static String forgedJwt() {
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        String header = encoder.encodeToString(
                "{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = encoder.encodeToString(
                "{\"sub\":\"forged-user\",\"iat\":1700000000,\"exp\":4102444800}"
                        .getBytes(StandardCharsets.UTF_8));
        String signature = encoder.encodeToString(
                "not-the-real-signature".getBytes(StandardCharsets.UTF_8));
        return header + "." + payload + "." + signature;
    }
}

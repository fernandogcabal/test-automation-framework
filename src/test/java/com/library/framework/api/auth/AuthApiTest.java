package com.library.framework.api.auth;

import com.library.framework.api.ApiClient;
import com.library.framework.config.ConfigManager;
import com.library.framework.models.dto.books.CreateBookRequestRecord;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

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
}

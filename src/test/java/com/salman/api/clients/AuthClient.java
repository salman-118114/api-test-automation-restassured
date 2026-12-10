package com.salman.api.clients;

import static io.restassured.RestAssured.given;

import com.salman.api.config.ConfigManager;
import com.salman.api.models.AuthRequest;
import com.salman.api.specs.SpecFactory;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuthClient {

    private static final Logger LOG = LoggerFactory.getLogger(AuthClient.class);
    private static volatile String cachedToken;

    @Step("POST /auth as {request.username}")
    public Response createToken(AuthRequest request) {
        return given().spec(SpecFactory.requestSpec())
                .body(request)
                .when().post("/auth");
    }

    /** Token for the configured admin user, fetched once and shared across threads. */
    public String adminToken() {
        if (cachedToken == null) {
            synchronized (AuthClient.class) {
                if (cachedToken == null) {
                    AuthRequest admin = new AuthRequest(
                            ConfigManager.get("auth.username"), ConfigManager.get("auth.password"));
                    cachedToken = createToken(admin).then().spec(SpecFactory.okJson())
                            .extract().path("token");
                    LOG.info("Fetched admin auth token");
                }
            }
        }
        return cachedToken;
    }
}

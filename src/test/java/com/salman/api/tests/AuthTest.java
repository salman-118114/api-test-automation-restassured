package com.salman.api.tests;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasKey;

import com.salman.api.base.BaseTest;
import com.salman.api.config.ConfigManager;
import com.salman.api.data.TestDataProviders;
import com.salman.api.models.AuthRequest;
import com.salman.api.specs.SpecFactory;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

@Epic("Restful Booker API")
@Feature("Authentication")
public class AuthTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "Valid credentials return a token matching the schema")
    @Severity(SeverityLevel.BLOCKER)
    public void validCredentialsReturnToken() {
        AuthRequest admin = new AuthRequest(ConfigManager.get("auth.username"), ConfigManager.get("auth.password"));
        authClient.createToken(admin)
                .then().spec(SpecFactory.okJson())
                .body(matchesJsonSchemaInClasspath("schemas/auth-token.json"));
    }

    @Test(groups = {"regression", "negative"}, dataProvider = "invalidCredentials",
            dataProviderClass = TestDataProviders.class,
            description = "Invalid credentials are rejected with 'Bad credentials' and no token")
    public void invalidCredentialsAreRejected(String scenario, AuthRequest request) {
        authClient.createToken(request)
                .then().spec(SpecFactory.okJson())
                .body("reason", equalTo("Bad credentials"))
                .body("$", not(hasKey("token")));
    }
}

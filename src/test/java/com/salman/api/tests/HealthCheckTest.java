package com.salman.api.tests;

import com.salman.api.base.BaseTest;
import com.salman.api.specs.SpecFactory;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

@Epic("Restful Booker API")
@Feature("Health check")
public class HealthCheckTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "API is up: GET /ping returns 201 Created")
    @Severity(SeverityLevel.BLOCKER)
    public void pingReturnsCreated() {
        bookingClient.ping().then().spec(SpecFactory.status(201));
    }
}

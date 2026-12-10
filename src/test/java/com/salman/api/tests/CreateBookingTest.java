package com.salman.api.tests;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

import com.salman.api.base.BaseTest;
import com.salman.api.data.BookingDataFactory;
import com.salman.api.data.TestDataProviders;
import com.salman.api.models.Booking;
import com.salman.api.models.BookingResponse;
import com.salman.api.specs.SpecFactory;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import java.util.Map;
import org.testng.annotations.Test;

@Epic("Restful Booker API")
@Feature("Create booking")
public class CreateBookingTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "Create a booking: response matches schema and echoes the request")
    @Severity(SeverityLevel.CRITICAL)
    public void createBookingReturnsIdAndEchoesPayload() {
        Booking request = BookingDataFactory.randomBooking();
        Response response = bookingClient.create(request);
        response.then().spec(SpecFactory.okJson())
                .body(matchesJsonSchemaInClasspath("schemas/create-booking-response.json"));

        BookingResponse created = response.as(BookingResponse.class);
        registerForCleanup(created.bookingid());
        assertThat(created.bookingid()).isPositive();
        assertThat(created.booking()).isEqualTo(request);
    }

    @Test(groups = {"regression"}, dataProvider = "bookingPayloads", dataProviderClass = TestDataProviders.class,
            description = "Data-driven create: different stays, prices and names are stored correctly")
    public void createBookingWithVariousPayloads(String scenario, Booking request) {
        BookingResponse created = bookingClient.create(request)
                .then().spec(SpecFactory.okJson())
                .extract().as(BookingResponse.class);
        registerForCleanup(created.bookingid());
        assertThat(created.booking()).as(scenario).isEqualTo(request);
    }

    @Test(groups = {"regression", "negative"},
            description = "Missing required fields are rejected (the API answers 500 rather than 400)")
    public void createBookingWithMissingFieldsIsRejected() {
        Response response = bookingClient.createRaw(Map.of("firstname", "OnlyFirstName"));
        // Known API behaviour: validation errors surface as 500. The key assertion is that nothing is created.
        assertThat(response.statusCode()).isIn(400, 500);
        assertThat(response.asString()).doesNotContain("bookingid");
    }
}

package com.salman.api.tests;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;

import com.salman.api.base.BaseTest;
import com.salman.api.models.Booking;
import com.salman.api.models.BookingResponse;
import com.salman.api.specs.SpecFactory;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import java.util.List;
import java.util.Map;
import org.testng.annotations.Test;

@Epic("Restful Booker API")
@Feature("Read booking")
public class GetBookingTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "GET by id returns the stored booking and matches the schema")
    public void getBookingById() {
        BookingResponse existing = givenExistingBooking();
        Booking fetched = bookingClient.get(existing.bookingid())
                .then().spec(SpecFactory.okJson())
                .body(matchesJsonSchemaInClasspath("schemas/booking.json"))
                .extract().as(Booking.class);
        assertThat(fetched).isEqualTo(existing.booking());
    }

    @Test(groups = {"regression"}, description = "GET /booking returns a non-empty list of booking ids")
    public void listBookingIds() {
        givenExistingBooking();
        bookingClient.search(Map.of())
                .then().spec(SpecFactory.okJson())
                .body(matchesJsonSchemaInClasspath("schemas/booking-ids.json"))
                .body("$", not(empty()));
    }

    @Test(groups = {"regression"}, description = "Filtering by first and last name finds the new booking")
    public void filterBookingsByName() {
        BookingResponse existing = givenExistingBooking();
        List<Integer> ids = bookingClient.search(Map.of(
                        "firstname", existing.booking().firstname(),
                        "lastname", existing.booking().lastname()))
                .then().spec(SpecFactory.okJson())
                .extract().jsonPath().getList("bookingid", Integer.class);
        assertThat(ids).contains(existing.bookingid());
    }

    @Test(groups = {"regression", "negative"}, description = "Unknown booking id returns 404")
    public void getUnknownBookingReturns404() {
        bookingClient.get(999_999_999).then().spec(SpecFactory.status(404));
    }
}

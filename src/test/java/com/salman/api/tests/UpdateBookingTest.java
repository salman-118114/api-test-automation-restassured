package com.salman.api.tests;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

import com.salman.api.base.BaseTest;
import com.salman.api.data.BookingDataFactory;
import com.salman.api.models.Booking;
import com.salman.api.models.BookingResponse;
import com.salman.api.specs.SpecFactory;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import java.util.Map;
import org.testng.annotations.Test;

@Epic("Restful Booker API")
@Feature("Update booking")
public class UpdateBookingTest extends BaseTest {

    @Test(groups = {"regression"}, description = "PUT with a valid token replaces the whole booking")
    public void fullUpdateWithToken() {
        BookingResponse existing = givenExistingBooking();
        Booking replacement = BookingDataFactory.randomBooking().withFirstname("Updated");

        Booking updated = bookingClient.update(existing.bookingid(), replacement, authClient.adminToken())
                .then().spec(SpecFactory.okJson())
                .extract().as(Booking.class);
        assertThat(updated).isEqualTo(replacement);

        Booking fetched = bookingClient.get(existing.bookingid()).as(Booking.class);
        assertThat(fetched).isEqualTo(replacement);
    }

    @Test(groups = {"regression"}, description = "PATCH changes only the given fields")
    public void partialUpdateChangesOnlyGivenFields() {
        BookingResponse existing = givenExistingBooking();
        Booking patched = bookingClient.partialUpdate(existing.bookingid(),
                        Map.of("firstname", "Patched", "totalprice", 999), authClient.adminToken())
                .then().spec(SpecFactory.okJson())
                .body("firstname", equalTo("Patched"))
                .body("totalprice", equalTo(999))
                .extract().as(Booking.class);

        Booking expected = existing.booking().withFirstname("Patched").withTotalprice(999);
        assertThat(patched).isEqualTo(expected);
    }

    @Test(groups = {"regression", "negative"}, description = "PUT without a token is forbidden (403)")
    public void updateWithoutTokenIsForbidden() {
        BookingResponse existing = givenExistingBooking();
        bookingClient.update(existing.bookingid(), BookingDataFactory.randomBooking(), null)
                .then().spec(SpecFactory.status(403));
    }

    @Test(groups = {"regression", "negative"}, description = "PUT with an invalid token is forbidden (403) and data is unchanged")
    public void updateWithInvalidTokenIsForbidden() {
        BookingResponse existing = givenExistingBooking();
        bookingClient.update(existing.bookingid(), BookingDataFactory.randomBooking(), "invalid-token-123")
                .then().spec(SpecFactory.status(403));
        assertThat(bookingClient.get(existing.bookingid()).as(Booking.class)).isEqualTo(existing.booking());
    }
}

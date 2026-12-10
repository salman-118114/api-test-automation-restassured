package com.salman.api.tests;

import com.salman.api.base.BaseTest;
import com.salman.api.models.BookingResponse;
import com.salman.api.specs.SpecFactory;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Epic("Restful Booker API")
@Feature("Delete booking")
public class DeleteBookingTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "DELETE with a token removes the booking (then GET is 404)")
    public void deleteWithTokenRemovesBooking() {
        BookingResponse existing = givenExistingBooking();
        bookingClient.delete(existing.bookingid(), authClient.adminToken())
                .then().spec(SpecFactory.status(201));
        bookingClient.get(existing.bookingid()).then().spec(SpecFactory.status(404));
    }

    @Test(groups = {"regression", "negative"}, description = "DELETE without a token is forbidden and the booking survives")
    public void deleteWithoutTokenIsForbidden() {
        BookingResponse existing = givenExistingBooking();
        bookingClient.delete(existing.bookingid(), null).then().spec(SpecFactory.status(403));
        bookingClient.get(existing.bookingid()).then().spec(SpecFactory.okJson());
    }
}

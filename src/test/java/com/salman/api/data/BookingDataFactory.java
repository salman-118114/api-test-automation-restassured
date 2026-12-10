package com.salman.api.data;

import com.salman.api.models.Booking;
import com.salman.api.models.BookingDates;
import java.time.LocalDate;
import java.util.Locale;
import net.datafaker.Faker;

/** Builds realistic, unique booking payloads so parallel runs never collide. */
public final class BookingDataFactory {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);

    private BookingDataFactory() {
    }

    public static Booking randomBooking() {
        LocalDate checkin = LocalDate.now().plusDays(FAKER.number().numberBetween(10, 60));
        return new Booking(
                FAKER.name().firstName(),
                FAKER.name().lastName(),
                FAKER.number().numberBetween(50, 2000),
                FAKER.bool().bool(),
                new BookingDates(checkin, checkin.plusDays(FAKER.number().numberBetween(1, 14))),
                FAKER.options().option("Breakfast", "Late checkout", "Airport transfer", "Extra bed"));
    }

    public static Booking booking(String first, String last, int price, boolean deposit, int nights, String needs) {
        LocalDate checkin = LocalDate.now().plusDays(30);
        return new Booking(first, last, price, deposit, new BookingDates(checkin, checkin.plusDays(nights)), needs);
    }
}

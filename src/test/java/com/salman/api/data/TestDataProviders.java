package com.salman.api.data;

import com.salman.api.models.AuthRequest;
import org.testng.annotations.DataProvider;

public final class TestDataProviders {

    private TestDataProviders() {
    }

    @DataProvider(name = "invalidCredentials")
    public static Object[][] invalidCredentials() {
        return new Object[][] {
                {"wrong password", new AuthRequest("admin", "wrong-password")},
                {"unknown user", new AuthRequest("not-a-user", "password123")},
                {"empty credentials", new AuthRequest("", "")},
        };
    }

    @DataProvider(name = "bookingPayloads", parallel = true)
    public static Object[][] bookingPayloads() {
        return new Object[][] {
                {"single night, deposit paid", BookingDataFactory.booking("Aisha", "Rahman", 120, true, 1, "Breakfast")},
                {"long stay, no deposit", BookingDataFactory.booking("Ravi", "Verma", 1850, false, 14, "Airport transfer")},
                {"zero price, unicode name", BookingDataFactory.booking("Zoë", "Đorđević", 0, true, 3, "Extra bed")},
        };
    }
}

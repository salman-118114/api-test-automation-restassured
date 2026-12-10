package com.salman.api.base;

import com.salman.api.clients.AuthClient;
import com.salman.api.config.ConfigManager;
import com.salman.api.clients.BookingClient;
import com.salman.api.data.BookingDataFactory;
import com.salman.api.models.BookingResponse;
import com.salman.api.specs.SpecFactory;
import io.restassured.RestAssured;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeSuite;

public abstract class BaseTest {

    protected final BookingClient bookingClient = new BookingClient();
    protected final AuthClient authClient = new AuthClient();
    private final List<Integer> createdIds = new CopyOnWriteArrayList<>();

    @BeforeSuite(alwaysRun = true)
    public void globalSetup() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        writeAllureEnvironment();
    }

    /** Shows the target environment on the Allure overview page. */
    private static void writeAllureEnvironment() {
        Path dir = Path.of(System.getProperty("allure.results.directory", "target/allure-results"));
        Properties env = new Properties();
        env.setProperty("Base.URL", ConfigManager.baseUrl());
        env.setProperty("Java", System.getProperty("java.version"));
        env.setProperty("OS", System.getProperty("os.name"));
        try {
            Files.createDirectories(dir);
            try (var out = Files.newOutputStream(dir.resolve("environment.properties"))) {
                env.store(out, "Allure environment");
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Creates a fresh booking (test data isolation) and registers it for cleanup. */
    protected BookingResponse givenExistingBooking() {
        BookingResponse created = bookingClient.create(BookingDataFactory.randomBooking())
                .then().spec(SpecFactory.okJson())
                .extract().as(BookingResponse.class);
        createdIds.add(created.bookingid());
        return created;
    }

    protected void registerForCleanup(int id) {
        createdIds.add(id);
    }

    @AfterClass(alwaysRun = true)
    public void cleanUp() {
        if (createdIds.isEmpty()) {
            return;
        }
        String token = authClient.adminToken();
        createdIds.forEach(id -> bookingClient.delete(id, token));
        createdIds.clear();
    }
}

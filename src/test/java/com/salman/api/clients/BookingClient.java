package com.salman.api.clients;

import static io.restassured.RestAssured.given;

import com.salman.api.models.Booking;
import com.salman.api.specs.SpecFactory;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BookingClient {

    private static final Logger LOG = LoggerFactory.getLogger(BookingClient.class);
    private static final String BOOKING = "/booking";
    private static final String BOOKING_BY_ID = "/booking/{id}";

    @Step("GET /ping")
    public Response ping() {
        return given().spec(SpecFactory.requestSpec()).when().get("/ping");
    }

    @Step("POST /booking")
    public Response create(Booking booking) {
        Response response = given().spec(SpecFactory.requestSpec()).body(booking).when().post(BOOKING);
        LOG.info("POST {} -> {}", BOOKING, response.statusCode());
        return response;
    }

    @Step("POST /booking with raw body")
    public Response createRaw(Object body) {
        return given().spec(SpecFactory.requestSpec()).body(body).when().post(BOOKING);
    }

    @Step("GET /booking/{id}")
    public Response get(int id) {
        Response response = given().spec(SpecFactory.requestSpec()).pathParam("id", id).when().get(BOOKING_BY_ID);
        LOG.info("GET /booking/{} -> {}", id, response.statusCode());
        return response;
    }

    @Step("GET /booking with filters {filters}")
    public Response search(Map<String, ?> filters) {
        return given().spec(SpecFactory.requestSpec()).queryParams(filters).when().get(BOOKING);
    }

    @Step("PUT /booking/{id}")
    public Response update(int id, Booking booking, String token) {
        return given().spec(token == null ? SpecFactory.requestSpec() : SpecFactory.authorizedSpec(token))
                .pathParam("id", id).body(booking).when().put(BOOKING_BY_ID);
    }

    @Step("PATCH /booking/{id}")
    public Response partialUpdate(int id, Map<String, ?> fields, String token) {
        return given().spec(SpecFactory.authorizedSpec(token))
                .pathParam("id", id).body(fields).when().patch(BOOKING_BY_ID);
    }

    @Step("DELETE /booking/{id}")
    public Response delete(int id, String token) {
        return given().spec(token == null ? SpecFactory.requestSpec() : SpecFactory.authorizedSpec(token))
                .pathParam("id", id).when().delete(BOOKING_BY_ID);
    }
}

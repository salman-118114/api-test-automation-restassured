package com.salman.api.specs;

import static org.hamcrest.Matchers.lessThan;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.salman.api.config.ConfigManager;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import java.util.concurrent.TimeUnit;

/** Reusable request/response specifications shared by every API client. */
public final class SpecFactory {

    private static final RestAssuredConfig CONFIG = RestAssuredConfig.config()
            .objectMapperConfig(new ObjectMapperConfig().jackson2ObjectMapperFactory((type, charset) ->
                    new com.fasterxml.jackson.databind.ObjectMapper()
                            .registerModule(new JavaTimeModule())
                            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)));

    private SpecFactory() {
    }

    public static RequestSpecification requestSpec() {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(ConfigManager.baseUrl())
                .setContentType(ContentType.JSON)
                .addHeader("Accept", "application/json") // the API answers 418 to RestAssured's multi-type JSON Accept header
                .setConfig(CONFIG)
                .addFilter(new AllureRestAssured());
        if (ConfigManager.getBoolean("request.log.enabled")) {
            builder.log(LogDetail.ALL);
        }
        return builder.build();
    }

    public static RequestSpecification authorizedSpec(String token) {
        return new RequestSpecBuilder()
                .addRequestSpecification(requestSpec())
                .addCookie("token", token)
                .build();
    }

    /** Successful JSON response that arrives within the configured SLA. */
    public static ResponseSpecification okJson() {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan((long) ConfigManager.getInt("response.time.max.ms")), TimeUnit.MILLISECONDS)
                .build();
    }

    public static ResponseSpecification status(int code) {
        return new ResponseSpecBuilder().expectStatusCode(code).build();
    }
}

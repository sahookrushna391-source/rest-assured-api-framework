package com.api.framework.utils;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static org.assertj.core.api.Assertions.assertThat;

public final class AssertionUtils {

    private static final Logger log = LogManager.getLogger(AssertionUtils.class);

    private AssertionUtils() {}

    public static void assertStatusCode(Response response, int expected) {
        log.info("Asserting status code: expected={}, actual={}", expected, response.getStatusCode());
        assertThat(response.getStatusCode())
                .as("HTTP status code")
                .isEqualTo(expected);
    }

    public static void assertResponseTime(Response response, long maxMs) {
        long actual = response.getTime();
        log.info("Response time: {}ms (max allowed: {}ms)", actual, maxMs);
        assertThat(actual)
                .as("Response time should be under %dms", maxMs)
                .isLessThan(maxMs);
    }

    public static void assertFieldNotNull(Response response, String jsonPath) {
        Object value = response.jsonPath().get(jsonPath);
        log.info("Asserting field '{}' is not null — value: {}", jsonPath, value);
        assertThat(value)
                .as("Field '%s' should not be null", jsonPath)
                .isNotNull();
    }

    public static void assertFieldEquals(Response response, String jsonPath, Object expected) {
        Object actual = response.jsonPath().get(jsonPath);
        log.info("Asserting field '{}': expected={}, actual={}", jsonPath, expected, actual);
        assertThat(actual)
                .as("Field '%s' value", jsonPath)
                .isEqualTo(expected);
    }

    public static void assertContentType(Response response, String expectedType) {
        assertThat(response.getContentType())
                .as("Content-Type header")
                .contains(expectedType);
    }

    public static void assertHeaderPresent(Response response, String headerName) {
        assertThat(response.getHeader(headerName))
                .as("Header '%s' should be present", headerName)
                .isNotNull();
    }
}

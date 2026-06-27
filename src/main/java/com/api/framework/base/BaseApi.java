package com.api.framework.base;

import com.api.framework.config.ConfigManager;
import com.api.framework.config.ConfigReader;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static org.hamcrest.Matchers.lessThan;

/**
 * Central REST Assured specification builder.
 * All API clients extend this class and call getRequestSpec() / getAuthRequestSpec().
 */
public abstract class BaseApi {

    private static final Logger log = LogManager.getLogger(BaseApi.class);
    protected static final ConfigReader config = ConfigManager.getInstance();

    static {
        RestAssured.baseURI = config.baseUrl();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected RequestSpecification getRequestSpec() {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(config.baseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured());

        if (config.logRequest())  builder.log(LogDetail.ALL);

        return builder.build();
    }

    protected RequestSpecification getAuthRequestSpec(String token) {
        return new RequestSpecBuilder()
                .addRequestSpecification(getRequestSpec())
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }

    protected ResponseSpecification getResponseSpec(int statusCode) {
        ResponseSpecBuilder builder = new ResponseSpecBuilder()
                .expectStatusCode(statusCode)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(config.maxResponseTime()));

        if (config.logResponse()) builder.log(LogDetail.ALL);

        return builder.build();
    }

    protected ResponseSpecification getNoContentResponseSpec(int statusCode) {
        return new ResponseSpecBuilder()
                .expectStatusCode(statusCode)
                .expectResponseTime(lessThan(config.maxResponseTime()))
                .build();
    }
}

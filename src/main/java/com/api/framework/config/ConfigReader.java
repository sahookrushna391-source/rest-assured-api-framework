package com.api.framework.config;

import org.aeonbits.owner.Config;

@Config.Sources("classpath:config.properties")
public interface ConfigReader extends Config {

    @Key("base.url")
    String baseUrl();

    @Key("auth.email")
    String authEmail();

    @Key("auth.password")
    String authPassword();

    @Key("auth.invalid.email")
    String invalidEmail();

    @Key("auth.invalid.password")
    String invalidPassword();

    @Key("connect.timeout")
    @DefaultValue("10000")
    int connectTimeout();

    @Key("read.timeout")
    @DefaultValue("20000")
    int readTimeout();

    @Key("max.response.time")
    @DefaultValue("3000")
    long maxResponseTime();

    @Key("log.request")
    @DefaultValue("true")
    boolean logRequest();

    @Key("log.response")
    @DefaultValue("true")
    boolean logResponse();

    @Key("extent.report.dir")
    @DefaultValue("reports/extent")
    String extentReportDir();
}

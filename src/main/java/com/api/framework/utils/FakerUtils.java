package com.api.framework.utils;

import com.github.javafaker.Faker;

import java.util.Locale;

public final class FakerUtils {

    private static final Faker faker = new Faker(Locale.ENGLISH);

    private FakerUtils() {}

    public static String firstName()  { return faker.name().firstName(); }
    public static String lastName()   { return faker.name().lastName(); }
    public static String fullName()   { return faker.name().fullName(); }
    public static String email()      { return faker.internet().emailAddress(); }
    public static String jobTitle()   { return faker.job().title(); }
    public static String company()    { return faker.company().name(); }
    public static String password()   { return "Test@" + faker.number().digits(4); }
}

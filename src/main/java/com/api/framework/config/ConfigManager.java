package com.api.framework.config;

import org.aeonbits.owner.ConfigFactory;

public final class ConfigManager {

    private static final ConfigReader INSTANCE =
            ConfigFactory.create(ConfigReader.class, System.getProperties(), System.getenv());

    private ConfigManager() {}

    public static ConfigReader getInstance() {
        return INSTANCE;
    }
}

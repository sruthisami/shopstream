package com.shopstream.inventoryservice.config;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;

/**
 * Stops start-up before any bean (and so before the DataSource) exists when DB_PASSWORD is missing.
 * Without it, an unset ${DB_PASSWORD} reaches PostgreSQL as literal text and fails with an
 * authentication error that never names the variable. Registered in META-INF/spring.factories.
 */
public class DatabasePasswordCheck implements EnvironmentPostProcessor {

    static final String VARIABLE = "DB_PASSWORD";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String password = environment.getProperty(VARIABLE);
        if (password == null || password.isBlank() || password.startsWith("${")) {
            throw new IllegalStateException(VARIABLE + " is not set. Set the " + VARIABLE
                    + " environment variable to the database password.");
        }
    }
}

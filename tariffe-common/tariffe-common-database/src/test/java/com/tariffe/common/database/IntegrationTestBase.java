package com.tariffe.common.database;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Base class for integration tests using Testcontainers.
 */
@Testcontainers
public abstract class IntegrationTestBase {

    @Container
    protected static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("tariffe_test")
                    .withUsername("test")
                    .withPassword("test");

    protected static String getJdbcUrl() {
        return postgres.getJdbcUrl();
    }

    protected static String getUsername() {
        return postgres.getUsername();
    }

    protected static String getPassword() {
        return postgres.getPassword();
    }
}

package com.coopcredit.infrastructure.testcontainers;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@TestConfiguration
public class PostgresTestContainer {

    @Container
    public static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("creditdb_test")
            .withUsername("postgres")
            .withPassword("postgres")
            .withExposedPorts(5432);

    @Bean
    public PostgreSQLContainer<?> postgresContainerBean() {
        return postgresContainer;
    }
}
package com.isharatraders.pos.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

@TestConfiguration(proxyBeanMethods = false)
public class PostgresTestContainerConfig {

    @Bean
    @ServiceConnection
    public PostgreSQLContainer postgreSQLContainer() {

        return new PostgreSQLContainer("postgres:17-alpine")
                .withDatabaseName("ishara_traders_pos_test")
                .withUsername("test_user")
                .withPassword("test_password");
    }
}
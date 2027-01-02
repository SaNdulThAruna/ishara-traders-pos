package com.isharatraders.pos.inventory;

import com.isharatraders.pos.config.PostgresTestContainerConfig;
import com.isharatraders.pos.inventory.service.InventoryBatchService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(PostgresTestContainerConfig.class)
class InventoryBatchServiceIntegrationTest {

    @Autowired
    private InventoryBatchService inventoryBatchService;

    @Autowired
    private PostgreSQLContainer postgreSQLContainer;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("Should load InventoryBatchService")
    void shouldLoadInventoryBatchService() {

        assertNotNull(inventoryBatchService);
    }

    @Test
    @DisplayName("Should start PostgreSQL test container")
    void shouldStartPostgreSQLContainer() {

        assertTrue(postgreSQLContainer.isRunning());
    }

    @Test
    @DisplayName("Should connect to isolated PostgreSQL test database")
    void shouldConnectToIsolatedDatabase() {

        String databaseName = jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class
        );

        assertEquals(
                "ishara_traders_pos_test",
                databaseName
        );

        assertNotEquals(
                "ishara_traders_pos",
                databaseName
        );
    }

    @Test
    @DisplayName("Should connect using test database credentials")
    void shouldUseTestDatabaseUser() {

        String databaseUser = jdbcTemplate.queryForObject(
                "SELECT current_user",
                String.class
        );

        assertEquals("test_user", databaseUser);
    }

    @Test
    @DisplayName("Should connect to PostgreSQL database engine")
    void shouldUsePostgreSQLDatabaseEngine() {

        String version = jdbcTemplate.queryForObject(
                "SELECT version()",
                String.class
        );

        assertNotNull(version);

        assertTrue(version.contains("PostgreSQL"));
    }
}
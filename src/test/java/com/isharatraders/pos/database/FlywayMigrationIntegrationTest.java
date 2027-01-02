package com.isharatraders.pos.database;

import com.isharatraders.pos.config.PostgresTestContainerConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(PostgresTestContainerConfig.class)
class FlywayMigrationIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("Should apply B4 baseline migration successfully")
    void shouldApplyBaselineMigration() {

        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM flyway_schema_history
                WHERE version = '4'
                  AND script = 'B4__baseline_initial_schema.sql'
                  AND success = TRUE
                """, Integer.class);

        assertEquals(1, count);
    }

    @Test
    @DisplayName("Should apply all migrations from V5 through V21")
    void shouldApplyAllRequiredMigrations() {

        List<String> versions = jdbcTemplate.queryForList("""
                SELECT version
                FROM flyway_schema_history
                WHERE success = TRUE
                  AND version IS NOT NULL
                """, String.class);

        for (int version = 5; version <= 21; version++) {

            assertTrue(
                    versions.contains(String.valueOf(version)),
                    "Missing migration V" + version
            );
        }
    }

    @Test
    @DisplayName("Should have no failed migrations")
    void shouldHaveNoFailedMigrations() {

        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM flyway_schema_history
                WHERE success = FALSE
                """, Integer.class);

        assertEquals(0, count);
    }

    @Test
    @DisplayName("Should create all required POS tables")
    void shouldCreateRequiredTables() {

        List<String> expectedTables = List.of(
                "businesses",
                "branches",
                "product_categories",
                "products",
                "suppliers",
                "purchase_orders",
                "purchase_order_items",
                "inventories",
                "inventory_batches",
                "stock_movements",
                "goods_receipts",
                "goods_receipt_items",
                "stock_adjustments",
                "stock_transfers",
                "stock_transfer_items",
                "stock_transfer_batches",
                "customers",
                "sales",
                "sale_items",
                "sale_item_batches",
                "customer_credit_payments",
                "customer_credit_payment_allocations"
        );

        List<String> actualTables = jdbcTemplate.queryForList("""
                SELECT table_name
                FROM information_schema.tables
                WHERE table_schema = 'public'
                  AND table_type = 'BASE TABLE'
                """, String.class);

        for (String table : expectedTables) {

            assertTrue(
                    actualTables.contains(table),
                    "Missing database table: " + table
            );
        }
    }

    @Test
    @DisplayName("Should store sale item FIFO cost with five decimal places")
    void shouldHaveCorrectSaleItemCostPrecision() {

        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.columns
                WHERE table_schema = 'public'
                  AND table_name = 'sale_items'
                  AND column_name = 'total_cost'
                  AND data_type = 'numeric'
                  AND numeric_precision = 24
                  AND numeric_scale = 5
                """, Integer.class);

        assertEquals(1, count);
    }

    @Test
    @DisplayName("Should create generated allocation cost column")
    void shouldHaveGeneratedAllocationCostColumn() {

        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.columns
                WHERE table_schema = 'public'
                  AND table_name = 'sale_item_batches'
                  AND column_name = 'total_cost'
                  AND numeric_precision = 24
                  AND numeric_scale = 5
                  AND is_generated = 'ALWAYS'
                """, Integer.class);

        assertEquals(1, count);
    }

    @Test
    @DisplayName("Should preserve three decimal inventory quantities")
    void shouldHaveCorrectInventoryQuantityPrecision() {

        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.columns
                WHERE table_schema = 'public'
                  AND table_name = 'inventory_batches'
                  AND column_name IN (
                      'received_quantity',
                      'remaining_quantity'
                  )
                  AND numeric_precision = 12
                  AND numeric_scale = 3
                """, Integer.class);

        assertEquals(2, count);
    }

    @Test
    @DisplayName("Should create unique sale item batch constraint")
    void shouldHaveUniqueBatchAllocationConstraint() {

        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.table_constraints
                WHERE table_schema = 'public'
                  AND table_name = 'sale_item_batches'
                  AND constraint_name =
                      'uk_sale_item_batches_item_batch'
                  AND constraint_type = 'UNIQUE'
                """, Integer.class);

        assertEquals(1, count);
    }

    @Test
    @DisplayName("Should create both batch allocation foreign keys")
    void shouldHaveBatchAllocationForeignKeys() {

        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.table_constraints
                WHERE table_schema = 'public'
                  AND table_name = 'sale_item_batches'
                  AND constraint_type = 'FOREIGN KEY'
                  AND constraint_name IN (
                      'fk_sale_item_batches_sale_item',
                      'fk_sale_item_batches_inventory_batch'
                  )
                """, Integer.class);

        assertEquals(2, count);
    }

    @Test
    @DisplayName("Should create inventory batch lookup index")
    void shouldHaveInventoryBatchLookupIndex() {

        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM pg_indexes
                WHERE schemaname = 'public'
                  AND tablename = 'sale_item_batches'
                  AND indexname =
                      'idx_sale_item_batches_inventory_batch_id'
                """, Integer.class);

        assertEquals(1, count);
    }
}
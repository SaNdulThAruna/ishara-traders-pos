package com.isharatraders.pos.fixture;

import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public class InventoryTestFixtures {

    private final JdbcTemplate jdbcTemplate;

    public InventoryTestFixtures(JdbcTemplate jdbcTemplate) {

        this.jdbcTemplate = jdbcTemplate;

        String databaseName = jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class
        );

        if (!"ishara_traders_pos_test".equals(databaseName)) {
            throw new IllegalStateException(
                    "Test fixtures must only run against the test database"
            );
        }
    }

    // Create business, branch and product category
    public TestShop createShop() {

        UUID businessId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();

        jdbcTemplate.update("""
                        INSERT INTO businesses (
                            id,
                            name,
                            currency,
                            active
                        )
                        VALUES (?, ?, ?, ?)
                        """,
                businessId,
                "Ishara Traders Test",
                "LKR",
                true
        );

        jdbcTemplate.update("""
                        INSERT INTO branches (
                            id,
                            business_id,
                            name,
                            code,
                            active
                        )
                        VALUES (?, ?, ?, ?, ?)
                        """,
                branchId,
                businessId,
                "Test Main Branch",
                "TEST-001",
                true
        );

        jdbcTemplate.update("""
                        INSERT INTO product_categories (
                            id,
                            business_id,
                            name,
                            active
                        )
                        VALUES (?, ?, ?, ?)
                        """,
                categoryId,
                businessId,
                "Test Category",
                true
        );

        return new TestShop(
                businessId,
                branchId,
                categoryId
        );
    }

    // Create a product and its initial inventory record
    public UUID createProduct(
            TestShop shop,
            String productName
    ) {

        UUID productId = UUID.randomUUID();
        UUID inventoryId = UUID.randomUUID();

        String sku = "TEST-" + productId;

        jdbcTemplate.update("""
                        INSERT INTO products (
                            id,
                            business_id,
                            category_id,
                            name_english,
                            sku,
                            unit,
                            retail_price,
                            our_price,
                            wholesale_price,
                            company_cost,
                            minimum_stock_level,
                            active
                        )
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                productId,
                shop.businessId(),
                shop.categoryId(),
                productName,
                sku,
                "KG",
                new BigDecimal("350.00"),
                new BigDecimal("330.00"),
                new BigDecimal("320.00"),
                new BigDecimal("250.00"),
                new BigDecimal("1.000"),
                true
        );

        jdbcTemplate.update("""
                        INSERT INTO inventories (
                            id,
                            business_id,
                            branch_id,
                            product_id,
                            quantity
                        )
                        VALUES (?, ?, ?, ?, ?)
                        """,
                inventoryId,
                shop.businessId(),
                shop.branchId(),
                productId,
                new BigDecimal("0.000")
        );

        return productId;
    }

    // Create inventory batch
    public UUID createBatch(
            TestShop shop,
            UUID productId,
            String quantity,
            String unitCost,
            OffsetDateTime receivedAt
    ) {

        return createBatch(
                shop,
                productId,
                quantity,
                unitCost,
                receivedAt,
                receivedAt
        );
    }

    // Create inventory batch with explicit timestamps
    public UUID createBatch(
            TestShop shop,
            UUID productId,
            String quantity,
            String unitCost,
            OffsetDateTime receivedAt,
            OffsetDateTime createdAt
    ) {

        UUID batchId = UUID.randomUUID();

        BigDecimal receivedQuantity =
                new BigDecimal(quantity);

        BigDecimal purchaseCost =
                new BigDecimal(unitCost);

        jdbcTemplate.update("""
                        INSERT INTO inventory_batches (
                            id,
                            business_id,
                            branch_id,
                            product_id,
                            batch_number,
                            received_quantity,
                            remaining_quantity,
                            unit_cost,
                            received_at,
                            created_at
                        )
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                batchId,
                shop.businessId(),
                shop.branchId(),
                productId,
                "TEST-BATCH-" + batchId,
                receivedQuantity,
                receivedQuantity,
                purchaseCost,
                receivedAt,
                createdAt
        );

        int updatedRows = jdbcTemplate.update("""
                        UPDATE inventories
                        SET quantity = quantity + ?
                        WHERE business_id = ?
                          AND branch_id = ?
                          AND product_id = ?
                        """,
                receivedQuantity,
                shop.businessId(),
                shop.branchId(),
                productId
        );

        if (updatedRows != 1) {
            throw new IllegalStateException(
                    "Expected exactly one inventory record"
            );
        }

        return batchId;
    }

    // Read remaining batch quantity directly from PostgreSQL
    public BigDecimal getBatchRemainingQuantity(
            UUID batchId
    ) {

        return jdbcTemplate.queryForObject("""
                        SELECT remaining_quantity
                        FROM inventory_batches
                        WHERE id = ?
                        """,
                BigDecimal.class,
                batchId
        );
    }

    // Read aggregate inventory directly from PostgreSQL
    public BigDecimal getInventoryQuantity(
            TestShop shop,
            UUID productId
    ) {

        return jdbcTemplate.queryForObject("""
                        SELECT quantity
                        FROM inventories
                        WHERE business_id = ?
                          AND branch_id = ?
                          AND product_id = ?
                        """,
                BigDecimal.class,
                shop.businessId(),
                shop.branchId(),
                productId
        );
    }

    // Count existing inventory batches
    public int getBatchCount(
            TestShop shop,
            UUID productId
    ) {

        Integer count = jdbcTemplate.queryForObject("""
                        SELECT COUNT(*)
                        FROM inventory_batches
                        WHERE business_id = ?
                          AND branch_id = ?
                          AND product_id = ?
                        """,
                Integer.class,
                shop.businessId(),
                shop.branchId(),
                productId
        );

        return count == null ? 0 : count;
    }

    // Reusable test shop information
    public record TestShop(
            UUID businessId,
            UUID branchId,
            UUID categoryId
    ) {
    }
}
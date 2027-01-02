package com.isharatraders.pos.fixture;

import com.isharatraders.pos.config.PostgresTestContainerConfig;
import com.isharatraders.pos.fixture.InventoryTestFixtures.TestShop;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(PostgresTestContainerConfig.class)
@Transactional
class InventoryTestFixturesIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private InventoryTestFixtures fixtures;

    private TestShop shop;

    private UUID productId;

    @BeforeEach
    void setUp() {

        fixtures = new InventoryTestFixtures(jdbcTemplate);

        shop = fixtures.createShop();

        productId = fixtures.createProduct(
                shop,
                "FIFO Test Rice"
        );
    }

    @Test
    @DisplayName("Should create test business branch and category")
    void shouldCreateTestShop() {

        assertNotNull(shop.businessId());
        assertNotNull(shop.branchId());
        assertNotNull(shop.categoryId());

        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM businesses b
                JOIN branches br
                    ON br.business_id = b.id
                JOIN product_categories pc
                    ON pc.business_id = b.id
                WHERE b.id = ?
                  AND br.id = ?
                  AND pc.id = ?
                """,
                Integer.class,
                shop.businessId(),
                shop.branchId(),
                shop.categoryId()
        );

        assertEquals(1, count);
    }

    @Test
    @DisplayName("Should create product with correct pricing")
    void shouldCreateProductWithCorrectPricing() {

        assertNotNull(productId);

        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM products
                WHERE id = ?
                  AND business_id = ?
                  AND category_id = ?
                  AND name_english = 'FIFO Test Rice'
                  AND unit = 'KG'
                  AND retail_price = 350.00
                  AND our_price = 330.00
                  AND wholesale_price = 320.00
                  AND company_cost = 250.00
                  AND active = TRUE
                """,
                Integer.class,
                productId,
                shop.businessId(),
                shop.categoryId()
        );

        assertEquals(1, count);
    }

    @Test
    @DisplayName("Should initialize inventory with zero quantity")
    void shouldInitializeInventoryWithZeroQuantity() {

        BigDecimal quantity =
                fixtures.getInventoryQuantity(shop, productId);

        assertEquals(
                new BigDecimal("0.000"),
                quantity
        );

        assertEquals(
                0,
                fixtures.getBatchCount(shop, productId)
        );
    }

    @Test
    @DisplayName("Should create a single inventory batch")
    void shouldCreateSingleInventoryBatch() {

        UUID batchId = fixtures.createBatch(
                shop,
                productId,
                "10.500",
                "280.00",
                OffsetDateTime.parse(
                        "2027-01-01T08:00:00+05:30"
                )
        );

        assertNotNull(batchId);

        assertEquals(
                1,
                fixtures.getBatchCount(shop, productId)
        );

        assertEquals(
                new BigDecimal("10.500"),
                fixtures.getBatchRemainingQuantity(batchId)
        );

        assertEquals(
                new BigDecimal("10.500"),
                fixtures.getInventoryQuantity(shop, productId)
        );
    }

    @Test
    @DisplayName("Should create multiple inventory batches")
    void shouldCreateMultipleInventoryBatches() {

        UUID firstBatchId = fixtures.createBatch(
                shop,
                productId,
                "10.500",
                "280.00",
                OffsetDateTime.parse(
                        "2027-01-01T08:00:00+05:30"
                )
        );

        UUID secondBatchId = fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "300.00",
                OffsetDateTime.parse(
                        "2027-01-02T08:00:00+05:30"
                )
        );

        assertNotEquals(firstBatchId, secondBatchId);

        assertEquals(
                2,
                fixtures.getBatchCount(shop, productId)
        );

        assertEquals(
                new BigDecimal("10.500"),
                fixtures.getBatchRemainingQuantity(firstBatchId)
        );

        assertEquals(
                new BigDecimal("5.000"),
                fixtures.getBatchRemainingQuantity(secondBatchId)
        );

        assertEquals(
                new BigDecimal("15.500"),
                fixtures.getInventoryQuantity(shop, productId)
        );

        BigDecimal inventoryValue =
                jdbcTemplate.queryForObject("""
                        SELECT SUM(remaining_quantity * unit_cost)
                        FROM inventory_batches
                        WHERE business_id = ?
                          AND branch_id = ?
                          AND product_id = ?
                        """,
                        BigDecimal.class,
                        shop.businessId(),
                        shop.branchId(),
                        productId
                );

        assertEquals(
                new BigDecimal("4440.00000"),
                inventoryValue
        );
    }

    @Test
    @DisplayName("Should support fractional quantities and purchase costs")
    void shouldSupportDecimalPrecision() {

        UUID batchId = fixtures.createBatch(
                shop,
                productId,
                "0.125",
                "285.75",
                OffsetDateTime.parse(
                        "2027-01-01T08:00:00+05:30"
                )
        );

        assertEquals(
                new BigDecimal("0.125"),
                fixtures.getBatchRemainingQuantity(batchId)
        );

        BigDecimal totalValue =
                jdbcTemplate.queryForObject("""
                        SELECT remaining_quantity * unit_cost
                        FROM inventory_batches
                        WHERE id = ?
                        """,
                        BigDecimal.class,
                        batchId
                );

        assertEquals(
                new BigDecimal("35.71875"),
                totalValue
        );
    }

    @Test
    @DisplayName("Should create independent inventory for multiple products")
    void shouldCreateIndependentProductInventories() {

        UUID secondProductId = fixtures.createProduct(
                shop,
                "FIFO Test Sugar"
        );

        fixtures.createBatch(
                shop,
                productId,
                "10.500",
                "280.00",
                OffsetDateTime.now()
        );

        fixtures.createBatch(
                shop,
                secondProductId,
                "25.000",
                "220.00",
                OffsetDateTime.now()
        );

        assertEquals(
                new BigDecimal("10.500"),
                fixtures.getInventoryQuantity(shop, productId)
        );

        assertEquals(
                new BigDecimal("25.000"),
                fixtures.getInventoryQuantity(shop, secondProductId)
        );

        assertEquals(
                1,
                fixtures.getBatchCount(shop, productId)
        );

        assertEquals(
                1,
                fixtures.getBatchCount(shop, secondProductId)
        );
    }
}
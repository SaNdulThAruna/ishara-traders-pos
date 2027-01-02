package com.isharatraders.pos.inventory;

import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.config.PostgresTestContainerConfig;
import com.isharatraders.pos.fixture.InventoryTestFixtures;
import com.isharatraders.pos.fixture.InventoryTestFixtures.TestShop;
import com.isharatraders.pos.inventory.dto.FifoDeductionResult;
import com.isharatraders.pos.inventory.service.InventoryBatchService;
import jakarta.persistence.EntityManager;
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
class FifoDeductionIntegrationTest {

    private static final OffsetDateTime FIRST_RECEIPT =
            OffsetDateTime.parse("2027-01-01T08:00:00+05:30");
    private static final OffsetDateTime SECOND_RECEIPT =
            OffsetDateTime.parse("2027-01-02T08:00:00+05:30");
    @Autowired
    private InventoryBatchService inventoryBatchService;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private EntityManager entityManager;
    private InventoryTestFixtures fixtures;
    private TestShop shop;
    private UUID productId;

    @BeforeEach
    void setUp() {

        fixtures = new InventoryTestFixtures(jdbcTemplate);

        shop = fixtures.createShop();

        productId = fixtures.createProduct(
                shop,
                "FIFO Integration Test Rice"
        );
    }

    private FifoDeductionResult deduct(String quantity) {

        return inventoryBatchService.deductStockFIFO(
                shop.businessId(),
                shop.branchId(),
                productId,
                new BigDecimal(quantity)
        );
    }

    private void flushAndClear() {

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @DisplayName("Should deduct stock from a single batch")
    void shouldDeductFromSingleBatch() {

        UUID batchId = fixtures.createBatch(
                shop,
                productId,
                "10.500",
                "280.00",
                FIRST_RECEIPT
        );

        FifoDeductionResult result = deduct("2.500");

        flushAndClear();

        assertEquals(
                new BigDecimal("8.000"),
                fixtures.getBatchRemainingQuantity(batchId)
        );

        assertEquals(1, result.allocations().size());

        assertEquals(
                new BigDecimal("2.500"),
                result.totalQuantity()
        );

        assertEquals(
                new BigDecimal("700.00000"),
                result.totalCost()
        );

        assertEquals(
                new BigDecimal("280.00"),
                result.averageUnitCost()
        );
    }

    @Test
    @DisplayName("Should deduct stock across multiple batches")
    void shouldDeductAcrossMultipleBatches() {

        UUID firstBatch = fixtures.createBatch(
                shop,
                productId,
                "10.500",
                "280.00",
                FIRST_RECEIPT
        );

        UUID secondBatch = fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "300.00",
                SECOND_RECEIPT
        );

        FifoDeductionResult result = deduct("12.000");

        flushAndClear();

        assertEquals(2, result.allocations().size());

        assertEquals(
                firstBatch,
                result.allocations().getFirst().inventoryBatchId()
        );

        assertEquals(
                secondBatch,
                result.allocations().getLast().inventoryBatchId()
        );

        assertEquals(
                new BigDecimal("0.000"),
                fixtures.getBatchRemainingQuantity(firstBatch)
        );

        assertEquals(
                new BigDecimal("3.500"),
                fixtures.getBatchRemainingQuantity(secondBatch)
        );

        assertEquals(
                new BigDecimal("12.000"),
                result.totalQuantity()
        );

        assertEquals(
                new BigDecimal("3390.00000"),
                result.totalCost()
        );

        assertEquals(
                new BigDecimal("282.50"),
                result.averageUnitCost()
        );
    }

    @Test
    @DisplayName("Should consume oldest batch regardless of insertion order")
    void shouldConsumeOldestBatchFirst() {

        UUID newerBatch = fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "300.00",
                SECOND_RECEIPT
        );

        UUID olderBatch = fixtures.createBatch(
                shop,
                productId,
                "10.500",
                "280.00",
                FIRST_RECEIPT
        );

        FifoDeductionResult result = deduct("3.000");

        flushAndClear();

        assertEquals(
                olderBatch,
                result.allocations().getFirst().inventoryBatchId()
        );

        assertEquals(
                new BigDecimal("7.500"),
                fixtures.getBatchRemainingQuantity(olderBatch)
        );

        assertEquals(
                new BigDecimal("5.000"),
                fixtures.getBatchRemainingQuantity(newerBatch)
        );
    }

    @Test
    @DisplayName("Should completely deplete an exact matching batch")
    void shouldDepleteExactBatchQuantity() {

        UUID batchId = fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "300.00",
                FIRST_RECEIPT
        );

        FifoDeductionResult result = deduct("5.000");

        flushAndClear();

        assertEquals(
                new BigDecimal("0.000"),
                fixtures.getBatchRemainingQuantity(batchId)
        );

        assertEquals(
                new BigDecimal("1500.00000"),
                result.totalCost()
        );

        assertEquals(1, result.allocations().size());
    }

    @Test
    @DisplayName("Should preserve decimal precision during FIFO deduction")
    void shouldPreserveDecimalPrecision() {

        UUID firstBatch = fixtures.createBatch(
                shop,
                productId,
                "1.500",
                "300.00",
                FIRST_RECEIPT
        );

        UUID secondBatch = fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "285.75",
                SECOND_RECEIPT
        );

        FifoDeductionResult result = deduct("1.625");

        flushAndClear();

        assertEquals(
                new BigDecimal("0.000"),
                fixtures.getBatchRemainingQuantity(firstBatch)
        );

        assertEquals(
                new BigDecimal("4.875"),
                fixtures.getBatchRemainingQuantity(secondBatch)
        );

        assertEquals(
                new BigDecimal("485.71875"),
                result.totalCost()
        );

        assertEquals(
                new BigDecimal("298.90"),
                result.averageUnitCost()
        );

        assertEquals(
                new BigDecimal("0.125"),
                result.allocations().getLast().quantity()
        );
    }

    @Test
    @DisplayName("Should skip previously depleted inventory batches")
    void shouldSkipDepletedBatches() {

        UUID firstBatch = fixtures.createBatch(
                shop,
                productId,
                "2.000",
                "280.00",
                FIRST_RECEIPT
        );

        UUID secondBatch = fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "300.00",
                SECOND_RECEIPT
        );

        deduct("2.000");

        flushAndClear();

        FifoDeductionResult result = deduct("1.000");

        flushAndClear();

        assertEquals(1, result.allocations().size());

        assertEquals(
                secondBatch,
                result.allocations().getFirst().inventoryBatchId()
        );

        assertEquals(
                new BigDecimal("0.000"),
                fixtures.getBatchRemainingQuantity(firstBatch)
        );

        assertEquals(
                new BigDecimal("4.000"),
                fixtures.getBatchRemainingQuantity(secondBatch)
        );

        assertEquals(
                new BigDecimal("300.00000"),
                result.totalCost()
        );
    }

    @Test
    @DisplayName("Should reject insufficient FIFO batch stock")
    void shouldRejectInsufficientBatchStock() {

        fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "280.00",
                FIRST_RECEIPT
        );

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> deduct("6.000")
        );

        assertTrue(
                exception.getMessage()
                        .contains("Insufficient batch stock")
        );
    }

    @Test
    @DisplayName("Should reject zero deduction quantity")
    void shouldRejectZeroQuantity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> deduct("0.000")
        );
    }

    @Test
    @DisplayName("Should reject negative deduction quantity")
    void shouldRejectNegativeQuantity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> deduct("-1.000")
        );
    }

    @Test
    @DisplayName("Should reject null deduction quantity")
    void shouldRejectNullQuantity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryBatchService.deductStockFIFO(
                        shop.businessId(),
                        shop.branchId(),
                        productId,
                        null
                )
        );
    }

    @Test
    @DisplayName("Should not deduct stock from another product")
    void shouldPreserveOtherProductInventory() {

        UUID secondProductId = fixtures.createProduct(
                shop,
                "FIFO Integration Test Sugar"
        );

        UUID riceBatch = fixtures.createBatch(
                shop,
                productId,
                "10.000",
                "280.00",
                FIRST_RECEIPT
        );

        UUID sugarBatch = fixtures.createBatch(
                shop,
                secondProductId,
                "20.000",
                "220.00",
                FIRST_RECEIPT
        );

        deduct("3.000");

        flushAndClear();

        assertEquals(
                new BigDecimal("7.000"),
                fixtures.getBatchRemainingQuantity(riceBatch)
        );

        assertEquals(
                new BigDecimal("20.000"),
                fixtures.getBatchRemainingQuantity(sugarBatch)
        );

    }

    @Test
    @DisplayName("Should use creation time when receipt timestamps are identical")
    void shouldUseCreatedAtWhenReceivedAtIsIdentical() {

        OffsetDateTime receivedAt =
                OffsetDateTime.parse("2027-01-01T08:00:00+05:30");

        // Intentionally insert the newer batch first
        UUID newerBatch = fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "300.00",
                receivedAt,
                receivedAt.plusSeconds(20)
        );

        UUID olderBatch = fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "280.00",
                receivedAt,
                receivedAt.plusSeconds(10)
        );

        FifoDeductionResult result = deduct("2.000");

        flushAndClear();

        assertEquals(1, result.allocations().size());

        assertEquals(
                olderBatch,
                result.allocations().getFirst().inventoryBatchId()
        );

        assertEquals(
                new BigDecimal("3.000"),
                fixtures.getBatchRemainingQuantity(olderBatch)
        );

        assertEquals(
                new BigDecimal("5.000"),
                fixtures.getBatchRemainingQuantity(newerBatch)
        );

        assertEquals(
                new BigDecimal("560.00000"),
                result.totalCost()
        );

        assertEquals(
                new BigDecimal("280.00"),
                result.averageUnitCost()
        );
    }

    @Test
    @DisplayName("Should use UUID when receipt and creation timestamps are identical")
    void shouldUseIdWhenAllTimestampsAreIdentical() {

        OffsetDateTime timestamp =
                OffsetDateTime.parse("2027-01-01T08:00:00+05:30");

        UUID firstBatch = fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "280.00",
                timestamp,
                timestamp
        );

        UUID secondBatch = fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "300.00",
                timestamp,
                timestamp
        );

        // Canonical UUID strings follow PostgreSQL UUID ordering
        boolean firstBatchHasLowerId =
                firstBatch.toString()
                        .compareTo(secondBatch.toString()) < 0;

        UUID expectedFirstBatch =
                firstBatchHasLowerId ? firstBatch : secondBatch;

        UUID expectedSecondBatch =
                firstBatchHasLowerId ? secondBatch : firstBatch;

        BigDecimal expectedUnitCost =
                firstBatchHasLowerId
                        ? new BigDecimal("280.00")
                        : new BigDecimal("300.00");

        FifoDeductionResult result = deduct("2.000");

        flushAndClear();

        assertEquals(1, result.allocations().size());

        assertEquals(
                expectedFirstBatch,
                result.allocations().getFirst().inventoryBatchId()
        );

        assertEquals(
                new BigDecimal("3.000"),
                fixtures.getBatchRemainingQuantity(expectedFirstBatch)
        );

        assertEquals(
                new BigDecimal("5.000"),
                fixtures.getBatchRemainingQuantity(expectedSecondBatch)
        );

        assertEquals(
                expectedUnitCost,
                result.averageUnitCost()
        );

        assertEquals(
                expectedUnitCost.multiply(new BigDecimal("2.000")),
                result.totalCost()
        );
    }

    @Test
    @DisplayName("Should allocate multiple batches in deterministic UUID order")
    void shouldAllocateMultipleBatchesInDeterministicOrder() {

        OffsetDateTime timestamp =
                OffsetDateTime.parse("2027-01-01T08:00:00+05:30");

        UUID batchA = fixtures.createBatch(
                shop,
                productId,
                "2.000",
                "280.00",
                timestamp,
                timestamp
        );

        UUID batchB = fixtures.createBatch(
                shop,
                productId,
                "2.000",
                "300.00",
                timestamp,
                timestamp
        );

        UUID batchC = fixtures.createBatch(
                shop,
                productId,
                "2.000",
                "320.00",
                timestamp,
                timestamp
        );

        UUID[] expectedOrder = {batchA, batchB, batchC};

        java.util.Arrays.sort(
                expectedOrder,
                java.util.Comparator.comparing(UUID::toString)
        );

        FifoDeductionResult result = deduct("5.000");

        flushAndClear();

        assertEquals(3, result.allocations().size());

        assertEquals(
                expectedOrder[0],
                result.allocations().get(0).inventoryBatchId()
        );

        assertEquals(
                expectedOrder[1],
                result.allocations().get(1).inventoryBatchId()
        );

        assertEquals(
                expectedOrder[2],
                result.allocations().get(2).inventoryBatchId()
        );

        assertEquals(
                new BigDecimal("0.000"),
                fixtures.getBatchRemainingQuantity(expectedOrder[0])
        );

        assertEquals(
                new BigDecimal("0.000"),
                fixtures.getBatchRemainingQuantity(expectedOrder[1])
        );

        assertEquals(
                new BigDecimal("1.000"),
                fixtures.getBatchRemainingQuantity(expectedOrder[2])
        );

        assertEquals(
                new BigDecimal("5.000"),
                result.totalQuantity()
        );

        assertEquals(
                new BigDecimal("2.000"),
                result.allocations().get(0).quantity()
        );

        assertEquals(
                new BigDecimal("2.000"),
                result.allocations().get(1).quantity()
        );

        assertEquals(
                new BigDecimal("1.000"),
                result.allocations().get(2).quantity()
        );
    }


}
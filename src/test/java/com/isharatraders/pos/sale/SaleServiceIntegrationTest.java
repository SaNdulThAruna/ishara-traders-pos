package com.isharatraders.pos.sale;

import com.isharatraders.pos.config.PostgresTestContainerConfig;
import com.isharatraders.pos.fixture.InventoryTestFixtures;
import com.isharatraders.pos.fixture.InventoryTestFixtures.TestShop;
import com.isharatraders.pos.sale.dto.CreateSaleRequest;
import com.isharatraders.pos.sale.dto.SaleItemRequest;
import com.isharatraders.pos.sale.dto.SaleItemResponse;
import com.isharatraders.pos.sale.dto.SaleResponse;
import com.isharatraders.pos.sale.service.SaleService;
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
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(PostgresTestContainerConfig.class)
@Transactional
class SaleServiceIntegrationTest {

    private static final OffsetDateTime FIRST_RECEIPT =
            OffsetDateTime.parse("2027-01-01T08:00:00+05:30");
    private static final OffsetDateTime SECOND_RECEIPT =
            OffsetDateTime.parse("2027-01-02T08:00:00+05:30");
    @Autowired
    private SaleService saleService;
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
                "FIFO Sale Integration Test Rice"
        );
    }

    private SaleItemRequest createSaleItem(
            UUID productId,
            String quantity
    ) {

        return new SaleItemRequest(
                productId,
                new BigDecimal(quantity),
                new BigDecimal("0.00")
        );
    }

    private CreateSaleRequest createCashSale(
            String paidAmount,
            List<SaleItemRequest> items
    ) {

        return new CreateSaleRequest(
                shop.branchId(),
                null,
                "CASH",
                new BigDecimal(paidAmount),
                new BigDecimal("0.00"),
                "Automated FIFO Integration Test",
                items
        );
    }

    private void flushAndClear() {

        entityManager.flush();
        entityManager.clear();
    }

    private void assertDecimal(
            String expected,
            BigDecimal actual
    ) {

        assertNotNull(actual);

        assertEquals(
                0,
                new BigDecimal(expected).compareTo(actual),
                "Expected " + expected + " but received " + actual
        );
    }

    @Test
    @DisplayName("Should complete sale with multiple FIFO batch allocations")
    void shouldCompleteSaleWithMultipleFifoBatches() {

        // 1. Create first inventory batch
        UUID firstBatchId = fixtures.createBatch(
                shop,
                productId,
                "10.500",
                "280.00",
                FIRST_RECEIPT
        );

        // 2. Create second inventory batch
        UUID secondBatchId = fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "300.00",
                SECOND_RECEIPT
        );

        // 3. Verify initial inventory
        assertDecimal(
                "15.500",
                fixtures.getInventoryQuantity(shop, productId)
        );

        // 4. Prepare checkout request
        CreateSaleRequest request = createCashSale(
                "5000.00",
                List.of(
                        createSaleItem(productId, "12.000")
                )
        );

        // 5. Execute actual checkout
        SaleResponse response = saleService.createSale(
                shop.businessId(),
                request
        );

        // 6. Verify sale response
        assertNotNull(response);
        assertNotNull(response.id());
        assertNotNull(response.saleNumber());
        assertNotNull(response.createdAt());

        assertEquals(shop.businessId(), response.businessId());
        assertEquals(shop.branchId(), response.branchId());

        assertEquals("COMPLETED", response.status());
        assertEquals("CASH", response.paymentType());

        assertDecimal("3960.00", response.subtotal());
        assertDecimal("0.00", response.discountAmount());
        assertDecimal("0.00", response.taxAmount());
        assertDecimal("3960.00", response.totalAmount());
        assertDecimal("5000.00", response.paidAmount());
        assertDecimal("1040.00", response.changeAmount());
        assertDecimal("0.00", response.balanceDue());

        // 7. Verify sale item response
        assertEquals(1, response.items().size());

        SaleItemResponse item =
                response.items().getFirst();

        assertNotNull(item.id());

        assertEquals(productId, item.productId());

        assertDecimal("12.000", item.quantity());
        assertDecimal("330.00", item.unitPrice());
        assertDecimal("282.50", item.unitCost());
        assertDecimal("3390.00000", item.totalCost());
        assertDecimal("3960.00", item.totalAmount());

        // 8. Verify actual gross profit
        BigDecimal grossProfit =
                item.totalAmount().subtract(item.totalCost());

        assertDecimal("570.00", grossProfit);

        // 9. Synchronize and clear persistence context
        flushAndClear();

        // 10. Verify aggregate inventory
        assertDecimal(
                "3.500",
                fixtures.getInventoryQuantity(shop, productId)
        );

        // 11. Verify FIFO batch quantities
        assertDecimal(
                "0.000",
                fixtures.getBatchRemainingQuantity(firstBatchId)
        );

        assertDecimal(
                "3.500",
                fixtures.getBatchRemainingQuantity(secondBatchId)
        );

        // 12. Verify persisted sale
        Integer saleCount = jdbcTemplate.queryForObject("""
                        SELECT COUNT(*)
                        FROM sales
                        WHERE id = ?
                          AND business_id = ?
                          AND branch_id = ?
                          AND status = 'COMPLETED'
                          AND total_amount = 3960.00
                        """,
                Integer.class,
                response.id(),
                shop.businessId(),
                shop.branchId()
        );

        assertEquals(1, saleCount);

        // 13. Verify persisted sale item
        Integer saleItemCount = jdbcTemplate.queryForObject("""
                        SELECT COUNT(*)
                        FROM sale_items
                        WHERE id = ?
                          AND sale_id = ?
                          AND product_id = ?
                          AND quantity = 12.000
                          AND unit_price = 330.00
                          AND unit_cost = 282.50
                          AND total_cost = 3390.00000
                          AND total_amount = 3960.00
                        """,
                Integer.class,
                item.id(),
                response.id(),
                productId
        );

        assertEquals(1, saleItemCount);

        // 14. Verify allocation count
        Integer allocationCount = jdbcTemplate.queryForObject("""
                        SELECT COUNT(*)
                        FROM sale_item_batches
                        WHERE sale_item_id = ?
                        """,
                Integer.class,
                item.id()
        );

        assertEquals(2, allocationCount);

        // 15. Verify first batch allocation
        Integer firstAllocation = jdbcTemplate.queryForObject("""
                        SELECT COUNT(*)
                        FROM sale_item_batches
                        WHERE sale_item_id = ?
                          AND inventory_batch_id = ?
                          AND quantity = 10.500
                          AND unit_cost = 280.00
                          AND total_cost = 2940.00000
                        """,
                Integer.class,
                item.id(),
                firstBatchId
        );

        assertEquals(1, firstAllocation);

        // 16. Verify second batch allocation
        Integer secondAllocation = jdbcTemplate.queryForObject("""
                        SELECT COUNT(*)
                        FROM sale_item_batches
                        WHERE sale_item_id = ?
                          AND inventory_batch_id = ?
                          AND quantity = 1.500
                          AND unit_cost = 300.00
                          AND total_cost = 450.00000
                        """,
                Integer.class,
                item.id(),
                secondBatchId
        );

        assertEquals(1, secondAllocation);

        // 17. Verify stock movement
        Integer movementCount = jdbcTemplate.queryForObject("""
                        SELECT COUNT(*)
                        FROM stock_movements
                        WHERE business_id = ?
                          AND branch_id = ?
                          AND product_id = ?
                          AND reference_id = ?
                          AND reference_type = 'SALE'
                          AND movement_type = 'STOCK_OUT'
                          AND quantity = 12.000
                          AND quantity_before = 15.500
                          AND quantity_after = 3.500
                        """,
                Integer.class,
                shop.businessId(),
                shop.branchId(),
                productId,
                response.id()
        );

        assertEquals(1, movementCount);

        // 18. Verify persisted sale retrieval
        SaleResponse persistedSale =
                saleService.getSaleById(
                        shop.businessId(),
                        response.id()
                );

        assertEquals(response.id(), persistedSale.id());

        assertEquals(
                response.saleNumber(),
                persistedSale.saleNumber()
        );

        assertDecimal(
                "3390.00000",
                persistedSale.items().getFirst().totalCost()
        );

        assertDecimal(
                "282.50",
                persistedSale.items().getFirst().unitCost()
        );
    }

    @Test
    @DisplayName("Should complete sale using a single FIFO batch")
    void shouldCompleteSaleWithSingleFifoBatch() {

        UUID batchId = fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "300.00",
                FIRST_RECEIPT
        );

        CreateSaleRequest request = createCashSale(
                "1000.00",
                List.of(
                        createSaleItem(productId, "2.000")
                )
        );

        SaleResponse response = saleService.createSale(
                shop.businessId(),
                request
        );

        // Verify checkout response
        assertEquals("COMPLETED", response.status());
        assertEquals(1, response.items().size());

        assertDecimal("660.00", response.subtotal());
        assertDecimal("660.00", response.totalAmount());
        assertDecimal("1000.00", response.paidAmount());
        assertDecimal("340.00", response.changeAmount());
        assertDecimal("0.00", response.balanceDue());

        SaleItemResponse item = response.items().getFirst();

        // Verify actual FIFO costing
        assertDecimal("2.000", item.quantity());
        assertDecimal("330.00", item.unitPrice());
        assertDecimal("300.00", item.unitCost());
        assertDecimal("600.00000", item.totalCost());
        assertDecimal("660.00", item.totalAmount());

        BigDecimal grossProfit =
                item.totalAmount().subtract(item.totalCost());

        assertDecimal("60.00", grossProfit);

        flushAndClear();

        // Verify inventory persistence
        assertDecimal(
                "3.000",
                fixtures.getInventoryQuantity(shop, productId)
        );

        assertDecimal(
                "3.000",
                fixtures.getBatchRemainingQuantity(batchId)
        );

        // Verify exactly one allocation
        Integer allocationCount = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM sale_item_batches
            WHERE sale_item_id = ?
            """,
                Integer.class,
                item.id()
        );

        assertEquals(1, allocationCount);

        // Verify allocation details
        Integer allocation = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM sale_item_batches
            WHERE sale_item_id = ?
              AND inventory_batch_id = ?
              AND quantity = 2.000
              AND unit_cost = 300.00
              AND total_cost = 600.00000
            """,
                Integer.class,
                item.id(),
                batchId
        );

        assertEquals(1, allocation);

        // Verify stock movement
        Integer movementCount = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM stock_movements
            WHERE reference_id = ?
              AND reference_type = 'SALE'
              AND product_id = ?
              AND movement_type = 'STOCK_OUT'
              AND quantity = 2.000
              AND quantity_before = 5.000
              AND quantity_after = 3.000
            """,
                Integer.class,
                response.id(),
                productId
        );

        assertEquals(1, movementCount);

        // Verify persisted financial values
        SaleResponse persistedSale =
                saleService.getSaleById(
                        shop.businessId(),
                        response.id()
                );

        SaleItemResponse persistedItem =
                persistedSale.items().getFirst();

        assertDecimal("300.00", persistedItem.unitCost());
        assertDecimal("600.00000", persistedItem.totalCost());
    }

    @Test
    @DisplayName("Should preserve exact FIFO cost during decimal quantity checkout")
    void shouldPreserveDecimalPrecisionDuringCheckout() {

        UUID firstBatchId = fixtures.createBatch(
                shop,
                productId,
                "1.500",
                "300.00",
                FIRST_RECEIPT
        );

        UUID secondBatchId = fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "285.75",
                SECOND_RECEIPT
        );

        CreateSaleRequest request = createCashSale(
                "1000.00",
                List.of(
                        createSaleItem(productId, "1.625")
                )
        );

        SaleResponse response = saleService.createSale(
                shop.businessId(),
                request
        );

        // Verify checkout response
        assertEquals("COMPLETED", response.status());
        assertEquals(1, response.items().size());

        assertDecimal("536.25", response.subtotal());
        assertDecimal("536.25", response.totalAmount());
        assertDecimal("463.75", response.changeAmount());
        assertDecimal("0.00", response.balanceDue());

        SaleItemResponse item = response.items().getFirst();

        // Verify decimal calculations
        assertDecimal("1.625", item.quantity());
        assertDecimal("330.00", item.unitPrice());
        assertDecimal("298.90", item.unitCost());
        assertDecimal("485.71875", item.totalCost());
        assertDecimal("536.25", item.totalAmount());

        // Verify exact gross profit
        BigDecimal grossProfit =
                item.totalAmount().subtract(item.totalCost());

        assertDecimal("50.53125", grossProfit);

        // Verify rounding difference is preserved
        BigDecimal roundedAverageBasedCost =
                item.unitCost().multiply(item.quantity());

        BigDecimal roundingDifference =
                item.totalCost().subtract(roundedAverageBasedCost);

        assertDecimal("485.71250", roundedAverageBasedCost);
        assertDecimal("0.00625", roundingDifference);

        flushAndClear();

        // Verify aggregate inventory
        assertDecimal(
                "4.875",
                fixtures.getInventoryQuantity(shop, productId)
        );

        // Verify batch quantities
        assertDecimal(
                "0.000",
                fixtures.getBatchRemainingQuantity(firstBatchId)
        );

        assertDecimal(
                "4.875",
                fixtures.getBatchRemainingQuantity(secondBatchId)
        );

        // Verify allocation count
        Integer allocationCount = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM sale_item_batches
            WHERE sale_item_id = ?
            """,
                Integer.class,
                item.id()
        );

        assertEquals(2, allocationCount);

        // Verify first allocation
        Integer firstAllocation = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM sale_item_batches
            WHERE sale_item_id = ?
              AND inventory_batch_id = ?
              AND quantity = 1.500
              AND unit_cost = 300.00
              AND total_cost = 450.00000
            """,
                Integer.class,
                item.id(),
                firstBatchId
        );

        assertEquals(1, firstAllocation);

        // Verify second allocation
        Integer secondAllocation = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM sale_item_batches
            WHERE sale_item_id = ?
              AND inventory_batch_id = ?
              AND quantity = 0.125
              AND unit_cost = 285.75
              AND total_cost = 35.71875
            """,
                Integer.class,
                item.id(),
                secondBatchId
        );

        assertEquals(1, secondAllocation);

        // Verify financial reconciliation
        BigDecimal allocatedTotalCost =
                jdbcTemplate.queryForObject("""
                    SELECT SUM(total_cost)
                    FROM sale_item_batches
                    WHERE sale_item_id = ?
                    """,
                        BigDecimal.class,
                        item.id()
                );

        assertDecimal("485.71875", allocatedTotalCost);

        assertEquals(
                0,
                item.totalCost().compareTo(allocatedTotalCost)
        );

        // Verify exact database precision
        BigDecimal persistedTotalCost =
                jdbcTemplate.queryForObject("""
                    SELECT total_cost
                    FROM sale_items
                    WHERE id = ?
                    """,
                        BigDecimal.class,
                        item.id()
                );

        assertNotNull(persistedTotalCost);
        assertEquals(5, persistedTotalCost.scale());

        assertDecimal("485.71875", persistedTotalCost);

        // Verify stock movement
        Integer movementCount = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM stock_movements
            WHERE reference_id = ?
              AND reference_type = 'SALE'
              AND product_id = ?
              AND movement_type = 'STOCK_OUT'
              AND quantity = 1.625
              AND quantity_before = 6.500
              AND quantity_after = 4.875
            """,
                Integer.class,
                response.id(),
                productId
        );

        assertEquals(1, movementCount);

        // Verify persisted sale retrieval
        SaleResponse persistedSale =
                saleService.getSaleById(
                        shop.businessId(),
                        response.id()
                );

        SaleItemResponse persistedItem =
                persistedSale.items().getFirst();

        assertDecimal("298.90", persistedItem.unitCost());
        assertDecimal("485.71875", persistedItem.totalCost());
    }

    @Test
    @DisplayName("Should apply item discount without changing FIFO cost")
    void shouldApplyItemDiscountWithoutChangingFifoCost() {

        UUID batchId = fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "280.00",
                FIRST_RECEIPT
        );

        SaleItemRequest saleItem = new SaleItemRequest(
                productId,
                new BigDecimal("2.000"),
                new BigDecimal("50.00")
        );

        CreateSaleRequest request = createCashSale(
                "1000.00",
                List.of(saleItem)
        );

        SaleResponse response = saleService.createSale(
                shop.businessId(),
                request
        );

        assertEquals("COMPLETED", response.status());

        assertDecimal("660.00", response.subtotal());
        assertDecimal("50.00", response.discountAmount());
        assertDecimal("610.00", response.totalAmount());
        assertDecimal("390.00", response.changeAmount());
        assertDecimal("0.00", response.balanceDue());

        SaleItemResponse item = response.items().getFirst();

        assertDecimal("330.00", item.unitPrice());
        assertDecimal("280.00", item.unitCost());
        assertDecimal("50.00", item.discountAmount());
        assertDecimal("610.00", item.totalAmount());
        assertDecimal("560.00", item.totalCost());

        BigDecimal grossProfit =
                response.totalAmount().subtract(item.totalCost());

        assertDecimal("50.00", grossProfit);

        flushAndClear();

        assertDecimal(
                "3.000",
                fixtures.getInventoryQuantity(shop, productId)
        );

        assertDecimal(
                "3.000",
                fixtures.getBatchRemainingQuantity(batchId)
        );

        SaleResponse persistedSale =
                saleService.getSaleById(
                        shop.businessId(),
                        response.id()
                );

        assertDecimal("50.00", persistedSale.discountAmount());
        assertDecimal("610.00", persistedSale.totalAmount());

        assertDecimal(
                "560.00",
                persistedSale.items().getFirst().totalCost()
        );
    }

    @Test
    @DisplayName("Should apply bill level discount correctly")
    void shouldApplyBillLevelDiscount() {

        fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "280.00",
                FIRST_RECEIPT
        );

        CreateSaleRequest request = new CreateSaleRequest(
                shop.branchId(),
                null,
                "CASH",
                new BigDecimal("1000.00"),
                new BigDecimal("100.00"),
                "Bill level discount test",
                List.of(
                        createSaleItem(productId, "2.000")
                )
        );

        SaleResponse response = saleService.createSale(
                shop.businessId(),
                request
        );

        assertEquals("COMPLETED", response.status());

        assertDecimal("660.00", response.subtotal());
        assertDecimal("100.00", response.discountAmount());
        assertDecimal("560.00", response.totalAmount());
        assertDecimal("440.00", response.changeAmount());
        assertDecimal("0.00", response.balanceDue());

        SaleItemResponse item = response.items().getFirst();

        // Bill discount does not modify the individual item
        assertDecimal("0.00", item.discountAmount());
        assertDecimal("660.00", item.totalAmount());
        assertDecimal("560.00", item.totalCost());

        BigDecimal grossProfit =
                response.totalAmount().subtract(item.totalCost());

        assertDecimal("0.00", grossProfit);

        flushAndClear();

        SaleResponse persistedSale =
                saleService.getSaleById(
                        shop.businessId(),
                        response.id()
                );

        assertDecimal("660.00", persistedSale.subtotal());
        assertDecimal("100.00", persistedSale.discountAmount());
        assertDecimal("560.00", persistedSale.totalAmount());

        assertDecimal(
                "3.000",
                fixtures.getInventoryQuantity(shop, productId)
        );
    }

    @Test
    @DisplayName("Should apply combined item and bill discounts correctly")
    void shouldApplyCombinedDiscounts() {

        fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "280.00",
                FIRST_RECEIPT
        );

        SaleItemRequest saleItem = new SaleItemRequest(
                productId,
                new BigDecimal("3.000"),
                new BigDecimal("25.00")
        );

        CreateSaleRequest request = new CreateSaleRequest(
                shop.branchId(),
                null,
                "CASH",
                new BigDecimal("1000.00"),
                new BigDecimal("40.00"),
                "Combined discount test",
                List.of(saleItem)
        );

        SaleResponse response = saleService.createSale(
                shop.businessId(),
                request
        );

        assertEquals("COMPLETED", response.status());

        assertDecimal("990.00", response.subtotal());
        assertDecimal("65.00", response.discountAmount());
        assertDecimal("925.00", response.totalAmount());
        assertDecimal("75.00", response.changeAmount());
        assertDecimal("0.00", response.balanceDue());

        SaleItemResponse item = response.items().getFirst();

        assertDecimal("25.00", item.discountAmount());
        assertDecimal("965.00", item.totalAmount());
        assertDecimal("840.00", item.totalCost());

        BigDecimal grossProfit =
                response.totalAmount().subtract(item.totalCost());

        assertDecimal("85.00", grossProfit);

        flushAndClear();

        SaleResponse persistedSale =
                saleService.getSaleById(
                        shop.businessId(),
                        response.id()
                );

        assertDecimal("65.00", persistedSale.discountAmount());
        assertDecimal("925.00", persistedSale.totalAmount());

        assertDecimal(
                "2.000",
                fixtures.getInventoryQuantity(shop, productId)
        );
    }

    @Test
    @DisplayName("Should round individual sale lines before calculating subtotal")
    void shouldRoundIndividualLinesBeforeCalculatingSubtotal() {

        UUID secondProductId = fixtures.createProduct(
                shop,
                "Rounding Test Sugar"
        );

        // Set fractional selling prices for this test
        jdbcTemplate.update("""
            UPDATE products
            SET our_price = 325.72
            WHERE id IN (?, ?)
            """,
                productId,
                secondProductId
        );

        fixtures.createBatch(
                shop,
                productId,
                "5.000",
                "280.00",
                FIRST_RECEIPT
        );

        fixtures.createBatch(
                shop,
                secondProductId,
                "5.000",
                "220.00",
                FIRST_RECEIPT
        );

        CreateSaleRequest request = createCashSale(
                "100.00",
                List.of(
                        createSaleItem(productId, "0.125"),
                        createSaleItem(secondProductId, "0.125")
                )
        );

        SaleResponse response = saleService.createSale(
                shop.businessId(),
                request
        );

        assertEquals("COMPLETED", response.status());
        assertEquals(2, response.items().size());

        // Verify individually rounded sale lines
        for (SaleItemResponse item : response.items()) {

            assertDecimal("325.72", item.unitPrice());
            assertDecimal("0.125", item.quantity());
            assertDecimal("40.72", item.totalAmount());

            assertEquals(2, item.totalAmount().scale());
        }

        // Verify checkout totals
        assertDecimal("81.44", response.subtotal());
        assertDecimal("81.44", response.totalAmount());
        assertDecimal("18.56", response.changeAmount());
        assertDecimal("0.00", response.balanceDue());

        // Verify receipt line reconciliation
        BigDecimal itemTotal = response.items()
                .stream()
                .map(SaleItemResponse::totalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertDecimal("81.44", itemTotal);

        assertEquals(
                0,
                response.totalAmount().compareTo(itemTotal)
        );

        // Verify FIFO cost remains precise
        BigDecimal totalCost = response.items()
                .stream()
                .map(SaleItemResponse::totalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertDecimal("62.50000", totalCost);

        BigDecimal grossProfit =
                response.totalAmount().subtract(totalCost);

        assertDecimal("18.94", grossProfit);

        flushAndClear();

        // Verify persisted sale totals
        SaleResponse persistedSale =
                saleService.getSaleById(
                        shop.businessId(),
                        response.id()
                );

        assertDecimal("81.44", persistedSale.subtotal());
        assertDecimal("81.44", persistedSale.totalAmount());
        assertDecimal("18.56", persistedSale.changeAmount());

        // Verify database line total consistency
        BigDecimal persistedLineTotal =
                jdbcTemplate.queryForObject("""
                    SELECT SUM(total_amount)
                    FROM sale_items
                    WHERE sale_id = ?
                    """,
                        BigDecimal.class,
                        response.id()
                );

        assertDecimal("81.44", persistedLineTotal);

        // Verify inventory deductions
        assertDecimal(
                "4.875",
                fixtures.getInventoryQuantity(shop, productId)
        );

        assertDecimal(
                "4.875",
                fixtures.getInventoryQuantity(shop, secondProductId)
        );
    }

    @Test
    @DisplayName("Should handle duplicate product lines with sequential FIFO deductions")
    void shouldHandleDuplicateProductLinesWithSequentialFifoDeductions() {

        // 1. Create inventory batches
        UUID firstBatchId = fixtures.createBatch(
                shop,
                productId,
                "2.000",
                "280.00",
                FIRST_RECEIPT
        );

        UUID secondBatchId = fixtures.createBatch(
                shop,
                productId,
                "3.000",
                "300.00",
                SECOND_RECEIPT
        );

        assertDecimal(
                "5.000",
                fixtures.getInventoryQuantity(shop, productId)
        );

        // 2. Simulate scanning the same product twice
        CreateSaleRequest request = createCashSale(
                "1000.00",
                List.of(
                        createSaleItem(productId, "1.250"),
                        createSaleItem(productId, "1.750")
                )
        );

        // 3. Execute checkout
        SaleResponse response = saleService.createSale(
                shop.businessId(),
                request
        );

        assertEquals("COMPLETED", response.status());
        assertEquals(2, response.items().size());

        assertDecimal("990.00", response.subtotal());
        assertDecimal("990.00", response.totalAmount());
        assertDecimal("10.00", response.changeAmount());
        assertDecimal("0.00", response.balanceDue());

        SaleItemResponse firstItem =
                response.items().getFirst();

        SaleItemResponse secondItem =
                response.items().getLast();

        // 4. Verify independent sale item records
        assertNotEquals(firstItem.id(), secondItem.id());

        assertEquals(productId, firstItem.productId());
        assertEquals(productId, secondItem.productId());

        // 5. Verify first item financial calculations
        assertDecimal("1.250", firstItem.quantity());
        assertDecimal("330.00", firstItem.unitPrice());
        assertDecimal("280.00", firstItem.unitCost());
        assertDecimal("350.00000", firstItem.totalCost());
        assertDecimal("412.50", firstItem.totalAmount());

        // 6. Verify second item financial calculations
        assertDecimal("1.750", secondItem.quantity());
        assertDecimal("330.00", secondItem.unitPrice());
        assertDecimal("291.43", secondItem.unitCost());
        assertDecimal("510.00000", secondItem.totalCost());
        assertDecimal("577.50", secondItem.totalAmount());

        // 7. Verify combined FIFO cost
        BigDecimal totalCost =
                firstItem.totalCost().add(secondItem.totalCost());

        assertDecimal("860.00000", totalCost);

        BigDecimal grossProfit =
                response.totalAmount().subtract(totalCost);

        assertDecimal("130.00", grossProfit);

        flushAndClear();

        // 8. Verify aggregate inventory
        assertDecimal(
                "2.000",
                fixtures.getInventoryQuantity(shop, productId)
        );

        // 9. Verify remaining batch quantities
        assertDecimal(
                "0.000",
                fixtures.getBatchRemainingQuantity(firstBatchId)
        );

        assertDecimal(
                "2.000",
                fixtures.getBatchRemainingQuantity(secondBatchId)
        );

        // 10. Verify persisted sale item count
        Integer saleItemCount = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM sale_items
            WHERE sale_id = ?
              AND product_id = ?
            """,
                Integer.class,
                response.id(),
                productId
        );

        assertEquals(2, saleItemCount);

        // 11. Verify total batch allocation count
        Integer allocationCount = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM sale_item_batches sib
            JOIN sale_items si
                ON si.id = sib.sale_item_id
            WHERE si.sale_id = ?
              AND si.product_id = ?
            """,
                Integer.class,
                response.id(),
                productId
        );

        assertEquals(3, allocationCount);

        // 12. Verify first item's batch allocation
        Integer firstAllocation = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM sale_item_batches
            WHERE sale_item_id = ?
              AND inventory_batch_id = ?
              AND quantity = 1.250
              AND unit_cost = 280.00
              AND total_cost = 350.00000
            """,
                Integer.class,
                firstItem.id(),
                firstBatchId
        );

        assertEquals(1, firstAllocation);

        // 13. Verify second item's first batch allocation
        Integer secondAllocation = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM sale_item_batches
            WHERE sale_item_id = ?
              AND inventory_batch_id = ?
              AND quantity = 0.750
              AND unit_cost = 280.00
              AND total_cost = 210.00000
            """,
                Integer.class,
                secondItem.id(),
                firstBatchId
        );

        assertEquals(1, secondAllocation);

        // 14. Verify second item's second batch allocation
        Integer thirdAllocation = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM sale_item_batches
            WHERE sale_item_id = ?
              AND inventory_batch_id = ?
              AND quantity = 1.000
              AND unit_cost = 300.00
              AND total_cost = 300.00000
            """,
                Integer.class,
                secondItem.id(),
                secondBatchId
        );

        assertEquals(1, thirdAllocation);

        // 15. Verify first stock movement
        Integer firstMovement = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM stock_movements
            WHERE reference_id = ?
              AND reference_type = 'SALE'
              AND product_id = ?
              AND movement_type = 'STOCK_OUT'
              AND quantity = 1.250
              AND quantity_before = 5.000
              AND quantity_after = 3.750
            """,
                Integer.class,
                response.id(),
                productId
        );

        assertEquals(1, firstMovement);

        // 16. Verify second stock movement
        Integer secondMovement = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM stock_movements
            WHERE reference_id = ?
              AND reference_type = 'SALE'
              AND product_id = ?
              AND movement_type = 'STOCK_OUT'
              AND quantity = 1.750
              AND quantity_before = 3.750
              AND quantity_after = 2.000
            """,
                Integer.class,
                response.id(),
                productId
        );

        assertEquals(1, secondMovement);

        // 17. Verify exactly two stock movements
        Integer movementCount = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM stock_movements
            WHERE reference_id = ?
              AND reference_type = 'SALE'
              AND product_id = ?
            """,
                Integer.class,
                response.id(),
                productId
        );

        assertEquals(2, movementCount);
    }

    @Test
    @DisplayName("Should complete multiple product checkout with independent FIFO allocations")
    void shouldCompleteMultipleProductCheckout() {

        // 1. Create second product
        UUID sugarProductId = fixtures.createProduct(
                shop,
                "FIFO Integration Test Sugar"
        );

        // 2. Configure different selling prices
        jdbcTemplate.update("""
            UPDATE products
            SET retail_price = 280.00,
                our_price = 260.00,
                wholesale_price = 250.00,
                company_cost = 210.00
            WHERE id = ?
            """,
                sugarProductId
        );

        // 3. Create rice inventory batches
        UUID firstRiceBatch = fixtures.createBatch(
                shop,
                productId,
                "2.000",
                "280.00",
                FIRST_RECEIPT
        );

        UUID secondRiceBatch = fixtures.createBatch(
                shop,
                productId,
                "3.000",
                "300.00",
                SECOND_RECEIPT
        );

        // 4. Create sugar inventory batch
        UUID sugarBatch = fixtures.createBatch(
                shop,
                sugarProductId,
                "10.000",
                "220.00",
                FIRST_RECEIPT
        );

        // 5. Verify initial inventory
        assertDecimal(
                "5.000",
                fixtures.getInventoryQuantity(shop, productId)
        );

        assertDecimal(
                "10.000",
                fixtures.getInventoryQuantity(shop, sugarProductId)
        );

        // 6. Create multiple-product checkout
        CreateSaleRequest request = createCashSale(
                "2000.00",
                List.of(
                        createSaleItem(productId, "2.500"),
                        createSaleItem(sugarProductId, "1.250")
                )
        );

        SaleResponse response = saleService.createSale(
                shop.businessId(),
                request
        );

        // 7. Verify sale totals
        assertEquals("COMPLETED", response.status());
        assertEquals("CASH", response.paymentType());
        assertEquals(2, response.items().size());

        assertDecimal("1150.00", response.subtotal());
        assertDecimal("0.00", response.discountAmount());
        assertDecimal("0.00", response.taxAmount());
        assertDecimal("1150.00", response.totalAmount());
        assertDecimal("2000.00", response.paidAmount());
        assertDecimal("850.00", response.changeAmount());
        assertDecimal("0.00", response.balanceDue());

        // 8. Verify original scanning order
        SaleItemResponse riceItem =
                response.items().getFirst();

        SaleItemResponse sugarItem =
                response.items().getLast();

        assertEquals(productId, riceItem.productId());
        assertEquals(sugarProductId, sugarItem.productId());

        assertNotEquals(riceItem.id(), sugarItem.id());

        // 9. Verify rice financial calculations
        assertDecimal("2.500", riceItem.quantity());
        assertDecimal("330.00", riceItem.unitPrice());
        assertDecimal("284.00", riceItem.unitCost());
        assertDecimal("710.00000", riceItem.totalCost());
        assertDecimal("825.00", riceItem.totalAmount());

        // 10. Verify sugar financial calculations
        assertDecimal("1.250", sugarItem.quantity());
        assertDecimal("260.00", sugarItem.unitPrice());
        assertDecimal("220.00", sugarItem.unitCost());
        assertDecimal("275.00000", sugarItem.totalCost());
        assertDecimal("325.00", sugarItem.totalAmount());

        // 11. Verify combined FIFO cost
        BigDecimal totalCost =
                riceItem.totalCost().add(sugarItem.totalCost());

        assertDecimal("985.00000", totalCost);

        BigDecimal grossProfit =
                response.totalAmount().subtract(totalCost);

        assertDecimal("165.00", grossProfit);

        flushAndClear();

        // 12. Verify aggregate inventory
        assertDecimal(
                "2.500",
                fixtures.getInventoryQuantity(shop, productId)
        );

        assertDecimal(
                "8.750",
                fixtures.getInventoryQuantity(shop, sugarProductId)
        );

        // 13. Verify inventory batch quantities
        assertDecimal(
                "0.000",
                fixtures.getBatchRemainingQuantity(firstRiceBatch)
        );

        assertDecimal(
                "2.500",
                fixtures.getBatchRemainingQuantity(secondRiceBatch)
        );

        assertDecimal(
                "8.750",
                fixtures.getBatchRemainingQuantity(sugarBatch)
        );

        // 14. Verify persisted sale items
        Integer saleItemCount = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM sale_items
            WHERE sale_id = ?
            """,
                Integer.class,
                response.id()
        );

        assertEquals(2, saleItemCount);

        // 15. Verify total FIFO allocation count
        Integer allocationCount = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM sale_item_batches sib
            JOIN sale_items si
                ON si.id = sib.sale_item_id
            WHERE si.sale_id = ?
            """,
                Integer.class,
                response.id()
        );

        assertEquals(3, allocationCount);

        // 16. Verify rice batch allocations
        Integer riceAllocations = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM sale_item_batches
            WHERE sale_item_id = ?
              AND (
                    (
                        inventory_batch_id = ?
                        AND quantity = 2.000
                        AND unit_cost = 280.00
                        AND total_cost = 560.00000
                    )
                    OR
                    (
                        inventory_batch_id = ?
                        AND quantity = 0.500
                        AND unit_cost = 300.00
                        AND total_cost = 150.00000
                    )
                  )
            """,
                Integer.class,
                riceItem.id(),
                firstRiceBatch,
                secondRiceBatch
        );

        assertEquals(2, riceAllocations);

        // 17. Verify sugar batch allocation
        Integer sugarAllocations = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM sale_item_batches
            WHERE sale_item_id = ?
              AND inventory_batch_id = ?
              AND quantity = 1.250
              AND unit_cost = 220.00
              AND total_cost = 275.00000
            """,
                Integer.class,
                sugarItem.id(),
                sugarBatch
        );

        assertEquals(1, sugarAllocations);

        // 18. Verify rice stock movement
        Integer riceMovement = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM stock_movements
            WHERE reference_id = ?
              AND reference_type = 'SALE'
              AND product_id = ?
              AND movement_type = 'STOCK_OUT'
              AND quantity = 2.500
              AND quantity_before = 5.000
              AND quantity_after = 2.500
            """,
                Integer.class,
                response.id(),
                productId
        );

        assertEquals(1, riceMovement);

        // 19. Verify sugar stock movement
        Integer sugarMovement = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM stock_movements
            WHERE reference_id = ?
              AND reference_type = 'SALE'
              AND product_id = ?
              AND movement_type = 'STOCK_OUT'
              AND quantity = 1.250
              AND quantity_before = 10.000
              AND quantity_after = 8.750
            """,
                Integer.class,
                response.id(),
                sugarProductId
        );

        assertEquals(1, sugarMovement);

        // 20. Verify financial reconciliation
        BigDecimal persistedAllocationCost =
                jdbcTemplate.queryForObject("""
                    SELECT SUM(sib.total_cost)
                    FROM sale_item_batches sib
                    JOIN sale_items si
                        ON si.id = sib.sale_item_id
                    WHERE si.sale_id = ?
                    """,
                        BigDecimal.class,
                        response.id()
                );

        assertDecimal("985.00000", persistedAllocationCost);

        // 21. Verify persisted sale retrieval
        SaleResponse persistedSale =
                saleService.getSaleById(
                        shop.businessId(),
                        response.id()
                );

        assertEquals(2, persistedSale.items().size());

        assertDecimal("1150.00", persistedSale.totalAmount());
        assertDecimal("850.00", persistedSale.changeAmount());

        BigDecimal persistedTotalCost =
                persistedSale.items()
                        .stream()
                        .map(SaleItemResponse::totalCost)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertDecimal("985.00000", persistedTotalCost);
    }
}
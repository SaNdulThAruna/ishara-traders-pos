package com.isharatraders.pos.inventory.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FifoDeductionResultTest {

    private FifoBatchAllocation createAllocation(
            String quantity,
            String unitCost
    ) {
        return new FifoBatchAllocation(
                UUID.randomUUID(),
                new BigDecimal(quantity),
                new BigDecimal(unitCost)
        );
    }

    @Test
    @DisplayName("Should calculate single batch allocation cost")
    void shouldCalculateSingleBatchAllocationCost() {

        FifoBatchAllocation allocation =
                createAllocation("2.000", "300.00");

        assertEquals(
                new BigDecimal("600.00000"),
                allocation.totalCost()
        );
    }

    @Test
    @DisplayName("Should calculate single batch FIFO deduction")
    void shouldCalculateSingleBatchDeduction() {

        FifoDeductionResult result = new FifoDeductionResult(
                List.of(
                        createAllocation("2.000", "300.00")
                )
        );

        assertEquals(1, result.allocations().size());

        assertEquals(
                new BigDecimal("2.000"),
                result.totalQuantity()
        );

        assertEquals(
                new BigDecimal("600.00000"),
                result.totalCost()
        );

        assertEquals(
                new BigDecimal("300.00"),
                result.averageUnitCost()
        );
    }

    @Test
    @DisplayName("Should calculate multiple batch FIFO deduction")
    void shouldCalculateMultipleBatchDeduction() {

        FifoDeductionResult result = new FifoDeductionResult(
                List.of(
                        createAllocation("10.500", "280.00"),
                        createAllocation("1.500", "300.00")
                )
        );

        assertEquals(2, result.allocations().size());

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
    @DisplayName("Should preserve five decimal places in allocation cost")
    void shouldPreserveAllocationCostPrecision() {

        FifoBatchAllocation allocation =
                createAllocation("0.125", "285.75");

        assertEquals(
                new BigDecimal("35.71875"),
                allocation.totalCost()
        );

        assertEquals(5, allocation.totalCost().scale());
    }

    @Test
    @DisplayName("Should preserve fractional FIFO total cost")
    void shouldPreserveFractionalTotalCost() {

        FifoDeductionResult result = new FifoDeductionResult(
                List.of(
                        createAllocation("1.500", "300.00"),
                        createAllocation("0.125", "285.75")
                )
        );

        assertEquals(
                new BigDecimal("1.625"),
                result.totalQuantity()
        );

        assertEquals(
                new BigDecimal("485.71875"),
                result.totalCost()
        );

        assertEquals(
                new BigDecimal("298.90"),
                result.averageUnitCost()
        );
    }

    @Test
    @DisplayName("Should preserve exact cost despite average cost rounding")
    void shouldPreserveExactCostDespiteRounding() {

        FifoDeductionResult result = new FifoDeductionResult(
                List.of(
                        createAllocation("1.500", "300.00"),
                        createAllocation("0.125", "285.75")
                )
        );

        BigDecimal roundedAverageBasedCost =
                result.averageUnitCost()
                        .multiply(result.totalQuantity());

        BigDecimal difference =
                result.totalCost()
                        .subtract(roundedAverageBasedCost);

        assertEquals(
                new BigDecimal("485.71250"),
                roundedAverageBasedCost
        );

        assertEquals(
                new BigDecimal("0.00625"),
                difference
        );

        assertNotEquals(
                0,
                result.totalCost()
                        .compareTo(roundedAverageBasedCost)
        );
    }

    @Test
    @DisplayName("Should calculate cost across three batches")
    void shouldCalculateThreeBatchDeduction() {

        FifoDeductionResult result = new FifoDeductionResult(
                List.of(
                        createAllocation("5.000", "100.00"),
                        createAllocation("3.000", "120.00"),
                        createAllocation("2.000", "150.00")
                )
        );

        assertEquals(3, result.allocations().size());

        assertEquals(
                new BigDecimal("10.000"),
                result.totalQuantity()
        );

        assertEquals(
                new BigDecimal("1160.00000"),
                result.totalCost()
        );

        assertEquals(
                new BigDecimal("116.00"),
                result.averageUnitCost()
        );
    }

    @Test
    @DisplayName("Should support minimum fractional quantity")
    void shouldSupportMinimumFractionalQuantity() {

        FifoDeductionResult result = new FifoDeductionResult(
                List.of(
                        createAllocation("0.001", "285.75")
                )
        );

        assertEquals(
                new BigDecimal("0.001"),
                result.totalQuantity()
        );

        assertEquals(
                new BigDecimal("0.28575"),
                result.totalCost()
        );

        assertEquals(
                new BigDecimal("285.75"),
                result.averageUnitCost()
        );
    }

    @Test
    @DisplayName("Should support zero purchase cost")
    void shouldSupportZeroPurchaseCost() {

        FifoDeductionResult result = new FifoDeductionResult(
                List.of(
                        createAllocation("5.000", "0.00")
                )
        );

        assertEquals(
                new BigDecimal("0.00000"),
                result.totalCost()
        );

        assertEquals(
                new BigDecimal("0.00"),
                result.averageUnitCost()
        );
    }

    @Test
    @DisplayName("Should reject empty allocation list")
    void shouldRejectEmptyAllocationList() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> new FifoDeductionResult(List.of())
                );

        assertEquals(
                "FIFO allocations cannot be empty",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Should reject null allocation list")
    void shouldRejectNullAllocationList() {

        assertThrows(
                NullPointerException.class,
                () -> new FifoDeductionResult(null)
        );
    }

    @Test
    @DisplayName("Should prevent modification of allocation list")
    void shouldPreventAllocationModification() {

        FifoDeductionResult result = new FifoDeductionResult(
                List.of(
                        createAllocation("2.000", "300.00")
                )
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> result.allocations().add(
                        createAllocation("1.000", "280.00")
                )
        );
    }

    @Test
    @DisplayName("Should protect allocations from external list changes")
    void shouldDefensivelyCopyAllocations() {

        List<FifoBatchAllocation> allocations =
                new ArrayList<>();

        allocations.add(
                createAllocation("2.000", "300.00")
        );

        FifoDeductionResult result =
                new FifoDeductionResult(allocations);

        allocations.clear();

        assertEquals(1, result.allocations().size());

        assertEquals(
                new BigDecimal("600.00000"),
                result.totalCost()
        );
    }

    @Test
    @DisplayName("Should calculate exact gross profit from FIFO cost")
    void shouldCalculateExactGrossProfit() {

        FifoDeductionResult result = new FifoDeductionResult(
                List.of(
                        createAllocation("1.500", "300.00"),
                        createAllocation("0.125", "285.75")
                )
        );

        BigDecimal revenue = new BigDecimal("536.25");

        BigDecimal grossProfit =
                revenue.subtract(result.totalCost());

        assertEquals(
                new BigDecimal("50.53125"),
                grossProfit
        );
    }
}
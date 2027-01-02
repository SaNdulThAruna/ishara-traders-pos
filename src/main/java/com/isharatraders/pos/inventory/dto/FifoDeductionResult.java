package com.isharatraders.pos.inventory.dto;

import com.isharatraders.pos.common.util.MoneyUtils;

import java.math.BigDecimal;
import java.util.List;

public record FifoDeductionResult(

        List<FifoBatchAllocation> allocations

) {

    public FifoDeductionResult {
        allocations = List.copyOf(allocations);

        if (allocations.isEmpty()) {
            throw new IllegalArgumentException(
                    "FIFO allocations cannot be empty"
            );
        }
    }

    public BigDecimal totalQuantity() {
        return allocations.stream()
                .map(FifoBatchAllocation::quantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal totalCost() {
        return allocations.stream()
                .map(FifoBatchAllocation::totalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal averageUnitCost() {
        return MoneyUtils.calculateAverageUnitCost(
                totalCost(),
                totalQuantity()
        );
    }

}
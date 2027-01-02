package com.isharatraders.pos.inventory.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record FifoBatchAllocation(

        UUID inventoryBatchId,
        BigDecimal quantity,
        BigDecimal unitCost

) {

    public BigDecimal totalCost() {
        return quantity.multiply(unitCost);
    }

}
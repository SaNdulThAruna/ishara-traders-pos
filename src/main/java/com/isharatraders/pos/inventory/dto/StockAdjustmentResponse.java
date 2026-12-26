package com.isharatraders.pos.inventory.dto;

import com.isharatraders.pos.inventory.entity.StockAdjustmentDirection;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record StockAdjustmentResponse(

        UUID id,

        UUID businessId,

        UUID branchId,

        UUID productId,

        StockAdjustmentDirection direction,

        BigDecimal quantity,

        BigDecimal unitCost,

        String reason,

        String notes,

        OffsetDateTime createdAt

) {
}

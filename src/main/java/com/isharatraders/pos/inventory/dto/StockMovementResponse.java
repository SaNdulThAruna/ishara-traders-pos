package com.isharatraders.pos.inventory.dto;

import com.isharatraders.pos.inventory.entity.StockMovementType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record StockMovementResponse(

        UUID id,
        UUID businessId,
        UUID branchId,
        String branchName,
        UUID productId,
        String productName,
        String sku,
        UUID inventoryId,
        StockMovementType movementType,
        BigDecimal quantity,
        BigDecimal quantityBefore,
        BigDecimal quantityAfter,
        String referenceType,
        UUID referenceId,
        String reason,
        String notes,
        OffsetDateTime createdAt

) {
}

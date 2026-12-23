package com.isharatraders.pos.inventory.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record InventoryResponse(

        UUID id,
        UUID businessId,
        UUID branchId,
        String branchName,
        UUID productId,
        String productName,
        String sku,
        String unit,
        BigDecimal quantity,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt

) {
}

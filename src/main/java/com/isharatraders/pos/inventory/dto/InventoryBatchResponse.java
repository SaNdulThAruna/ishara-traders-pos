package com.isharatraders.pos.inventory.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;


public record InventoryBatchResponse(

        UUID id,
        UUID businessId,
        UUID branchId,
        UUID productId,
        String productName,
        String sku,
        UUID goodsReceiptItemId,
        String batchNumber,
        BigDecimal receivedQuantity,
        BigDecimal remainingQuantity,
        BigDecimal unitCost,
        OffsetDateTime receivedAt,
        OffsetDateTime createdAt

) {
}

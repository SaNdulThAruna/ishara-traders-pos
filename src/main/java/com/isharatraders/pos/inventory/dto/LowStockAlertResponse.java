package com.isharatraders.pos.inventory.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record LowStockAlertResponse(

        UUID inventoryId,
        UUID branchId,
        String branchName,
        UUID productId,
        String productName,
        String sku,
        String barcode,
        String unit,
        BigDecimal currentStock,
        BigDecimal minimumStockLevel,
        BigDecimal shortageQuantity

) {
}

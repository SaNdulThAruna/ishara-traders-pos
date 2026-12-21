package com.isharatraders.pos.purchaseorder.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PurchaseOrderItemResponse(

        UUID id,

        UUID productId,

        String productName,

        String sku,

        BigDecimal quantity,

        String unit,

        BigDecimal unitCost,

        BigDecimal lineTotal,

        BigDecimal receivedQuantity

) {
}
